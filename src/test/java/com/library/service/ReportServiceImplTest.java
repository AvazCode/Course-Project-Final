package com.library.service;

import com.library.entity.Book;
import com.library.entity.Genre;
import com.library.entity.Member;
import com.library.service.exception.ServiceException;
import com.library.service.exception.ValidationException;
import com.library.service.impl.LoanServiceImpl;
import com.library.service.impl.ReportServiceImpl;
import com.library.support.InMemoryBookDao;
import com.library.support.InMemoryLoanDao;
import com.library.support.InMemoryMemberDao;
import com.library.support.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportServiceImplTest {

    private InMemoryBookDao bookDao;
    private InMemoryMemberDao memberDao;
    private MutableClock clock;
    private LoanService loanService;
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        bookDao = new InMemoryBookDao();
        memberDao = new InMemoryMemberDao();
        InMemoryLoanDao loanDao = new InMemoryLoanDao();
        clock = new MutableClock(LocalDate.of(2026, 4, 1));
        loanService = new LoanServiceImpl(loanDao, bookDao, memberDao, LoanPolicy.defaultPolicy(), clock);
        reportService = new ReportServiceImpl(bookDao, memberDao, loanDao, loanService, clock);
    }

    private long book(String isbn, String title, int copies) throws Exception {
        return bookDao.save(new Book(0, isbn, title, "Author", 2000, Genre.FICTION, copies, copies)).getId();
    }

    private long member(String email) throws Exception {
        return memberDao.save(new Member(0, email, email, "+1 555 0101", clock.today(), true)).getId();
    }

    @Test
    void statisticsSummarizeLibraryState() throws Exception {
        long first = book("1111111111", "First", 3);
        long second = book("2222222222", "Second", 1);
        long alice = member("alice@example.com");
        long bob = member("bob@example.com");
        loanService.issueBook(first, alice);
        loanService.issueBook(second, bob);
        clock.plusDays(LoanPolicy.DEFAULT_LOAN_PERIOD_DAYS + 4);

        ReportService.LibraryStatistics stats = reportService.getStatistics();
        assertEquals(2, stats.titles());
        assertEquals(4, stats.totalCopies());
        assertEquals(2, stats.availableCopies());
        assertEquals(2, stats.members());
        assertEquals(2, stats.activeLoans());
        assertEquals(2, stats.overdueLoans());
        assertEquals(new BigDecimal("4.00"), stats.outstandingFines());
    }

    @Test
    void popularBooksAreOrderedByLoanCount() throws Exception {
        long popular = book("1111111111", "Popular", 5);
        long rare = book("2222222222", "Rare", 5);
        book("3333333333", "Never borrowed", 5);
        long alice = member("alice@example.com");
        long bob = member("bob@example.com");
        loanService.issueBook(popular, alice);
        loanService.issueBook(popular, bob);
        loanService.issueBook(rare, bob);

        List<ReportService.PopularBook> top = reportService.getMostPopularBooks(5);
        assertEquals(2, top.size());
        assertEquals("Popular", top.get(0).title());
        assertEquals(2, top.get(0).timesBorrowed());
        assertEquals(1, reportService.getMostPopularBooks(1).size());
    }

    @Test
    void limitMustBePositive() {
        assertThrows(ValidationException.class, () -> reportService.getMostPopularBooks(0));
    }

    @Test
    void emptyLibraryHasZeroStatistics() throws ServiceException {
        ReportService.LibraryStatistics stats = reportService.getStatistics();
        assertEquals(0, stats.titles());
        assertEquals(BigDecimal.ZERO, stats.outstandingFines());
    }
}
