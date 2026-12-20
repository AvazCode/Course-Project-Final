package com.library.service.impl;

import com.library.dao.BookDao;
import com.library.dao.LoanDao;
import com.library.dao.MemberDao;
import com.library.entity.Book;
import com.library.entity.Loan;
import com.library.entity.LoanStatus;
import com.library.entity.Member;
import com.library.service.LoanPolicy;
import com.library.service.LoanService;
import com.library.service.exception.BusinessRuleException;
import com.library.service.exception.EntityNotFoundException;
import com.library.service.exception.ServiceException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class LoanServiceImpl extends AbstractService implements LoanService {

    private final LoanDao loanDao;
    private final BookDao bookDao;
    private final MemberDao memberDao;
    private final LoanPolicy policy;
    private final Clock clock;

    public LoanServiceImpl(LoanDao loanDao, BookDao bookDao, MemberDao memberDao,
                           LoanPolicy policy, Clock clock) {
        this.loanDao = loanDao;
        this.bookDao = bookDao;
        this.memberDao = memberDao;
        this.policy = policy;
        this.clock = clock;
    }

    @Override
    public Loan issueBook(long bookId, long memberId) throws ServiceException {
        Book book = withDao(() -> bookDao.findById(bookId))
                .orElseThrow(() -> new EntityNotFoundException("Book", bookId));
        Member member = withDao(() -> memberDao.findById(memberId))
                .orElseThrow(() -> new EntityNotFoundException("Member", memberId));
        checkCanBorrow(book, member);

        LocalDate today = today();
        Loan loan = new Loan(0, bookId, memberId, today, today.plusDays(policy.getLoanPeriodDays()), null);
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        withDao(() -> bookDao.save(book));
        return withDao(() -> loanDao.save(loan));
    }

    @Override
    public ReturnResult returnBook(long loanId) throws ServiceException {
        Loan loan = findOpenLoan(loanId);
        LocalDate today = today();
        long overdueDays = overdueDays(loan, today);
        BigDecimal fine = calculateFine(loan);

        loan.setReturnDate(today);
        withDao(() -> loanDao.save(loan));
        Optional<Book> borrowedBook = withDao(() -> bookDao.findById(loan.getBookId()));
        if (borrowedBook.isPresent()) {
            Book book = borrowedBook.get();
            book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
            withDao(() -> bookDao.save(book));
        }
        return new ReturnResult(loan, overdueDays, fine);
    }

    @Override
    public Loan extendLoan(long loanId) throws ServiceException {
        Loan loan = findOpenLoan(loanId);
        if (loan.getStatus(today()) == LoanStatus.OVERDUE) {
            throw new BusinessRuleException("Overdue loan " + loanId + " cannot be extended; return the book first");
        }
        loan.setDueDate(loan.getDueDate().plusDays(policy.getLoanPeriodDays()));
        return withDao(() -> loanDao.save(loan));
    }

    @Override
    public List<Loan> findActiveLoans() throws ServiceException {
        return withDao(loanDao::findNotReturned);
    }

    @Override
    public List<Loan> findOverdueLoans() throws ServiceException {
        LocalDate today = today();
        return findActiveLoans().stream()
                .filter(loan -> loan.getStatus(today) == LoanStatus.OVERDUE)
                .toList();
    }

    @Override
    public List<Loan> findLoansByMember(long memberId) throws ServiceException {
        withDao(() -> memberDao.findById(memberId))
                .orElseThrow(() -> new EntityNotFoundException("Member", memberId));
        return withDao(() -> loanDao.findByMemberId(memberId));
    }

    @Override
    public BigDecimal calculateFine(Loan loan) {
        LocalDate until = loan.isReturned() ? loan.getReturnDate() : today();
        return policy.getFinePerDay().multiply(BigDecimal.valueOf(overdueDays(loan, until)));
    }

    private void checkCanBorrow(Book book, Member member) throws ServiceException {
        if (!member.isActive()) {
            throw new BusinessRuleException("Member " + member.getFullName() + " is inactive");
        }
        if (!book.isAvailable()) {
            throw new BusinessRuleException("No free copies of '" + book.getTitle() + "' are available");
        }
        List<Loan> openLoans = withDao(() -> loanDao.findByMemberId(member.getId())).stream()
                .filter(loan -> !loan.isReturned())
                .toList();
        LocalDate today = today();
        if (openLoans.stream().anyMatch(loan -> loan.getStatus(today) == LoanStatus.OVERDUE)) {
            throw new BusinessRuleException("Member " + member.getFullName() + " has overdue books");
        }
        if (openLoans.size() >= policy.getMaxActiveLoans()) {
            throw new BusinessRuleException("Member " + member.getFullName() + " reached the limit of "
                    + policy.getMaxActiveLoans() + " books");
        }
        if (openLoans.stream().anyMatch(loan -> loan.getBookId() == book.getId())) {
            throw new BusinessRuleException("Member " + member.getFullName() + " already borrowed '"
                    + book.getTitle() + "'");
        }
    }

    private Loan findOpenLoan(long loanId) throws ServiceException {
        Loan loan = withDao(() -> loanDao.findById(loanId))
                .orElseThrow(() -> new EntityNotFoundException("Loan", loanId));
        if (loan.isReturned()) {
            throw new BusinessRuleException("Loan " + loanId + " was already closed on " + loan.getReturnDate());
        }
        return loan;
    }

    private static long overdueDays(Loan loan, LocalDate until) {
        return Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), until));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
