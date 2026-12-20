package com.library.dao.mapper;

import com.library.entity.Loan;

import java.time.LocalDate;
import java.util.List;

public class LoanMapper implements EntityMapper<Loan> {

    private static final int FIELD_COUNT = 6;

    @Override
    public List<String> toFields(Loan loan) {
        return List.of(
                String.valueOf(loan.getId()),
                String.valueOf(loan.getBookId()),
                String.valueOf(loan.getMemberId()),
                loan.getIssueDate().toString(),
                loan.getDueDate().toString(),
                loan.getReturnDate() == null ? "" : loan.getReturnDate().toString());
    }

    @Override
    public Loan fromFields(List<String> fields) {
        MapperSupport.requireFieldCount(fields, FIELD_COUNT, "loan");
        String returnDate = fields.get(5);
        return new Loan(
                Long.parseLong(fields.get(0)),
                Long.parseLong(fields.get(1)),
                Long.parseLong(fields.get(2)),
                LocalDate.parse(fields.get(3)),
                LocalDate.parse(fields.get(4)),
                returnDate.isBlank() ? null : LocalDate.parse(returnDate));
    }
}
