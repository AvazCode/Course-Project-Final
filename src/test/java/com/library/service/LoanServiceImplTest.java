package com.library.service;

import com.library.entity.Book;
import com.library.entity.Genre;
import com.library.entity.Loan;
import com.library.entity.Member;
import com.library.service.exception.BusinessRuleException;
import com.library.service.exception.EntityNotFoundException;
import com.library.service.exception.ServiceException;
import com.library.service.impl.LoanServiceImpl;
import com.library.support.InMemoryBookDao;
import com.library.support.InMemoryLoanDao;
import com.library.support.InMemoryMemberDao;
import com.library.support.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoanServiceImplTest {

    private static final LocalDate START = LocalDate.of(2026, 2, 1);
    private static final LoanPolicy POLICY = new LoanPolicy(14, 2, new BigDecimal("0.50"));

    private InMemoryBookDao bookDao;
    private InMemoryMemberDao memberDao;
    private MutableClock clock;
    private LoanService service;
    private long bookId;
    private long memberId;

    @BeforeEach
    void setUp() throws Exception {
        bookDao = new InMemoryBookDao();
        memberDao = new InMemoryMemberDao();
        clock = new MutableClock(START);
        service = new LoanServiceImpl(new InMemoryLoanDao(), bookDao, memberDao, POLICY, clock);
        bookId = addBook("1111111111", 2);
        memberId = addMember("alice@example.com", true);
    }

    private long addBook(String isbn, int copies) throws Exception {
        return bookDao.save(new Book(0, isbn, "Book " + isbn, "Author", 2000, Genre.FICTION, copies, copies)).getId();
    }

    private long addMember(String email, boolean active) throws Exception {
        return memberDao.save(new Member(0, "Member " + email, email, "+1 555 0101", START, active)).getId();
    }

    @Test
    void issuingBookCreatesLoanAndDecreasesAvailableCopies() throws Exception {
        Loan loan = service.issueBook(bookId, memberId);
        assertEquals(START, loan.getIssueDate());
        assertEquals(START.plusDays(14), loan.getDueDate());
        assertEquals(1, bookDao.findById(bookId).orElseThrow().getAvailableCopies());
    }

    @Test
    void bookWithoutFreeCopiesCannotBeIssued() throws Exception {
        long single = addBook("2222222222", 1);
        service.issueBook(single, memberId);
        long other = addMember("bob@example.com", true);
        assertThrows(BusinessRuleException.class, () -> service.issueBook(single, other));
    }

    @Test
    void inactiveMemberCannotBorrow() throws Exception {
        long inactive = addMember("old@example.com", false);
        assertThrows(BusinessRuleException.class, () -> service.issueBook(bookId, inactive));
    }

    @Test
    void sameBookCannotBeBorrowedTwiceBySameMember() throws ServiceException {
        service.issueBook(bookId, memberId);
        assertThrows(BusinessRuleException.class, () -> service.issueBook(bookId, memberId));
    }

    @Test
    void memberLoanLimitIsEnforced() throws Exception {
        service.issueBook(bookId, memberId);
        service.issueBook(addBook("2222222222", 1), memberId);
        long third = addBook("3333333333", 1);
        assertThrows(BusinessRuleException.class, () -> service.issueBook(third, memberId));
    }

    @Test
    void memberWithOverdueBookCannotBorrow() throws Exception {
        service.issueBook(bookId, memberId);
        clock.plusDays(20);
        long another = addBook("2222222222", 1);
        assertThrows(BusinessRuleException.class, () -> service.issueBook(another, memberId));
    }

    @Test
    void unknownBookOrMemberIsReported() {
        assertThrows(EntityNotFoundException.class, () -> service.issueBook(99, memberId));
        assertThrows(EntityNotFoundException.class, () -> service.issueBook(bookId, 99));
    }

    @Test
    void returnOnTimeHasNoFineAndRestoresCopy() throws Exception {
        Loan loan = service.issueBook(bookId, memberId);
        clock.plusDays(14);
        LoanService.ReturnResult result = service.returnBook(loan.getId());
        assertEquals(0, result.overdueDays());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.fine()));
        assertEquals(START.plusDays(14), result.loan().getReturnDate());
        assertEquals(2, bookDao.findById(bookId).orElseThrow().getAvailableCopies());
    }

    @Test
    void lateReturnIsFined() throws ServiceException {
        Loan loan = service.issueBook(bookId, memberId);
        clock.plusDays(17);
        LoanService.ReturnResult result = service.returnBook(loan.getId());
        assertEquals(3, result.overdueDays());
        assertEquals(new BigDecimal("1.50"), result.fine());
    }

    @Test
    void loanCannotBeReturnedTwice() throws ServiceException {
        Loan loan = service.issueBook(bookId, memberId);
        service.returnBook(loan.getId());
        assertThrows(BusinessRuleException.class, () -> service.returnBook(loan.getId()));
    }

    @Test
    void activeLoanCanBeExtendedButOverdueCannot() throws ServiceException {
        Loan loan = service.issueBook(bookId, memberId);
        assertEquals(START.plusDays(28), service.extendLoan(loan.getId()).getDueDate());
        clock.plusDays(30);
        assertThrows(BusinessRuleException.class, () -> service.extendLoan(loan.getId()));
    }

    @Test
    void overdueLoansAreListedSeparately() throws Exception {
        service.issueBook(bookId, memberId);
        clock.plusDays(10);
        service.issueBook(addBook("2222222222", 1), memberId);
        clock.plusDays(5);
        assertEquals(2, service.findActiveLoans().size());
        assertEquals(1, service.findOverdueLoans().size());
        assertEquals(2, service.findLoansByMember(memberId).size());
    }
}
