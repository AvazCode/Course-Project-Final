package com.library.dao.impl;

import com.library.dao.DaoException;
import com.library.dao.LoanDao;
import com.library.dao.mapper.LoanMapper;
import com.library.entity.Loan;

import java.nio.file.Path;
import java.util.List;

public class FileLoanDao extends AbstractFileDao<Loan> implements LoanDao {

    public FileLoanDao(Path file) {
        super(file, new LoanMapper());
    }

    @Override
    public List<Loan> findByMemberId(long memberId) throws DaoException {
        return findBy(loan -> loan.getMemberId() == memberId);
    }

    @Override
    public List<Loan> findByBookId(long bookId) throws DaoException {
        return findBy(loan -> loan.getBookId() == bookId);
    }

    @Override
    public List<Loan> findNotReturned() throws DaoException {
        return findBy(loan -> !loan.isReturned());
    }
}
