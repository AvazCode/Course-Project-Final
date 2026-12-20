package com.library.dao;

import com.library.entity.Loan;

import java.util.List;

public interface LoanDao extends GenericDao<Loan> {

    List<Loan> findByMemberId(long memberId) throws DaoException;

    List<Loan> findByBookId(long bookId) throws DaoException;

    /**
     * @return loans whose books have not been returned yet
     */
    List<Loan> findNotReturned() throws DaoException;
}
