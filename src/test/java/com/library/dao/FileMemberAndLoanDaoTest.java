package com.library.dao;

import com.library.dao.impl.FileLoanDao;
import com.library.dao.impl.FileMemberDao;
import com.library.entity.Loan;
import com.library.entity.Member;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileMemberAndLoanDaoTest {

    private static final LocalDate DATE = LocalDate.of(2026, 3, 1);

    @TempDir
    Path tempDir;

    @Test
    void memberIsFoundByEmailAndName() throws DaoException {
        FileMemberDao dao = new FileMemberDao(tempDir.resolve("members.csv"));
        dao.save(new Member(0, "Alice Johnson", "alice@example.com", "+1 555 0101", DATE, true));
        dao.save(new Member(0, "Bob Smith", "bob@example.com", "+1 555 0102", DATE, false));

        assertEquals("Bob Smith", dao.findByEmail("BOB@example.com").orElseThrow().getFullName());
        assertEquals(1, dao.findByName("alice").size());
        Member reloaded = new FileMemberDao(tempDir.resolve("members.csv")).findById(2).orElseThrow();
        assertEquals(DATE, reloaded.getRegistrationDate());
        assertTrue(!reloaded.isActive());
    }

    @Test
    void loansAreFilteredAndReturnDateIsOptional() throws DaoException {
        Path file = tempDir.resolve("loans.csv");
        FileLoanDao dao = new FileLoanDao(file);
        dao.save(new Loan(0, 1, 10, DATE, DATE.plusDays(14), null));
        dao.save(new Loan(0, 2, 10, DATE, DATE.plusDays(14), DATE.plusDays(3)));
        dao.save(new Loan(0, 1, 20, DATE, DATE.plusDays(14), null));

        FileLoanDao reopened = new FileLoanDao(file);
        assertEquals(2, reopened.findByMemberId(10).size());
        assertEquals(2, reopened.findByBookId(1).size());
        assertEquals(2, reopened.findNotReturned().size());
        assertNull(reopened.findById(1).orElseThrow().getReturnDate());
        assertEquals(DATE.plusDays(3), reopened.findById(2).orElseThrow().getReturnDate());
    }
}
