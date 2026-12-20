package com.library.service;

import com.library.entity.Loan;
import com.library.service.exception.ServiceException;

import java.math.BigDecimal;
import java.util.List;

public interface LoanService {

    Loan issueBook(long bookId, long memberId) throws ServiceException;

    /**
     * Registers the return of a borrowed book.
     *
     * @return the closed loan together with the fine to pay
     */
    ReturnResult returnBook(long loanId) throws ServiceException;

    Loan extendLoan(long loanId) throws ServiceException;

    List<Loan> findActiveLoans() throws ServiceException;

    List<Loan> findOverdueLoans() throws ServiceException;

    List<Loan> findLoansByMember(long memberId) throws ServiceException;

    BigDecimal calculateFine(Loan loan);

    /**
     * Result of returning a book.
     */
    record ReturnResult(Loan loan, long overdueDays, BigDecimal fine) {
    }
}
