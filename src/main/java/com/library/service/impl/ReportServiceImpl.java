package com.library.service.impl;

import com.library.dao.BookDao;
import com.library.dao.LoanDao;
import com.library.dao.MemberDao;
import com.library.entity.Book;
import com.library.entity.Loan;
import com.library.entity.LoanStatus;
import com.library.service.LoanService;
import com.library.service.ReportService;
import com.library.service.exception.ServiceException;
import com.library.service.validation.Validator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ReportServiceImpl extends AbstractService implements ReportService {

    private final BookDao bookDao;
    private final MemberDao memberDao;
    private final LoanDao loanDao;
    private final LoanService loanService;
    private final Clock clock;

    public ReportServiceImpl(BookDao bookDao, MemberDao memberDao, LoanDao loanDao,
                             LoanService loanService, Clock clock) {
        this.bookDao = bookDao;
        this.memberDao = memberDao;
        this.loanDao = loanDao;
        this.loanService = loanService;
        this.clock = clock;
    }

    @Override
    public LibraryStatistics getStatistics() throws ServiceException {
        List<Book> books = withDao(bookDao::findAll);
        List<Loan> openLoans = withDao(loanDao::findNotReturned);
        int members = withDao(memberDao::findAll).size();
        LocalDate today = LocalDate.now(clock);

        int totalCopies = books.stream().mapToInt(Book::getTotalCopies).sum();
        int availableCopies = books.stream().mapToInt(Book::getAvailableCopies).sum();
        int overdue = (int) openLoans.stream().filter(loan -> loan.getStatus(today) == LoanStatus.OVERDUE).count();
        BigDecimal fines = openLoans.stream()
                .map(loanService::calculateFine)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new LibraryStatistics(books.size(), totalCopies, availableCopies, members,
                openLoans.size(), overdue, fines);
    }

    @Override
    public List<PopularBook> getMostPopularBooks(int limit) throws ServiceException {
        Validator.requirePositive(limit, "Limit");
        Map<Long, Long> loansPerBook = withDao(loanDao::findAll).stream()
                .collect(Collectors.groupingBy(Loan::getBookId, Collectors.counting()));
        Map<Long, Book> books = withDao(bookDao::findAll).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));

        return loansPerBook.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(entry -> Optional.ofNullable(books.get(entry.getKey()))
                        .map(book -> new PopularBook(book.getTitle(), book.getAuthor(), entry.getValue())))
                .flatMap(Optional::stream)
                .limit(limit)
                .toList();
    }
}
