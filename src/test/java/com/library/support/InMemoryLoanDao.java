package com.library.support;

import com.library.dao.DaoException;
import com.library.dao.LoanDao;
import com.library.entity.Loan;

import java.util.List;

public class InMemoryLoanDao extends InMemoryDao<Loan> implements LoanDao {

    public InMemoryLoanDao() {
        super(l -> new Loan(l.getId(), l.getBookId(), l.getMemberId(), l.getIssueDate(),
                l.getDueDate(), l.getReturnDate()));
    }

    @Override
    public List<Loan> findByMemberId(long memberId) throws DaoException {
        return filter(l -> l.getMemberId() == memberId);
    }

    @Override
    public List<Loan> findByBookId(long bookId) throws DaoException {
        return filter(l -> l.getBookId() == bookId);
    }

    @Override
    public List<Loan> findNotReturned() throws DaoException {
        return filter(l -> l.getReturnDate() == null);
    }
}
