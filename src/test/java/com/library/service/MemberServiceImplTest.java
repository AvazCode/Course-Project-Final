package com.library.service;

import com.library.entity.Loan;
import com.library.entity.Member;
import com.library.service.exception.BusinessRuleException;
import com.library.service.exception.ServiceException;
import com.library.service.exception.ValidationException;
import com.library.service.impl.MemberServiceImpl;
import com.library.support.InMemoryLoanDao;
import com.library.support.InMemoryMemberDao;
import com.library.support.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberServiceImplTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 5, 10);

    private InMemoryLoanDao loanDao;
    private MemberService service;

    @BeforeEach
    void setUp() {
        loanDao = new InMemoryLoanDao();
        service = new MemberServiceImpl(new InMemoryMemberDao(), loanDao, new MutableClock(TODAY));
    }

    @Test
    void registeredMemberIsActiveAndDated() throws ServiceException {
        Member member = service.register(" Alice Johnson ", "Alice@Example.com", "+1 555 0101");
        assertEquals("Alice Johnson", member.getFullName());
        assertEquals("alice@example.com", member.getEmail());
        assertEquals(TODAY, member.getRegistrationDate());
        assertTrue(member.isActive());
    }

    @Test
    void emailMustBeUnique() throws ServiceException {
        service.register("Alice", "alice@example.com", "+1 555 0101");
        assertThrows(ValidationException.class,
                () -> service.register("Another Alice", "ALICE@example.com", "+1 555 0102"));
    }

    @Test
    void contactsCanBeUpdatedKeepingOwnEmail() throws ServiceException {
        Member member = service.register("Alice", "alice@example.com", "+1 555 0101");
        Member updated = service.updateContacts(member.getId(), "alice@example.com", "+1 555 9999");
        assertEquals("+1 555 9999", updated.getPhone());
    }

    @Test
    void memberWithBooksCannotBeDeactivated() throws Exception {
        Member member = service.register("Alice", "alice@example.com", "+1 555 0101");
        loanDao.save(new Loan(0, 1, member.getId(), TODAY, TODAY.plusDays(14), null));
        assertThrows(BusinessRuleException.class, () -> service.deactivate(member.getId()));
    }

    @Test
    void memberIsDeactivatedOnlyOnce() throws ServiceException {
        Member member = service.register("Alice", "alice@example.com", "+1 555 0101");
        assertFalse(service.deactivate(member.getId()).isActive());
        assertThrows(BusinessRuleException.class, () -> service.deactivate(member.getId()));
    }

    @Test
    void searchByNameRequiresText() throws ServiceException {
        service.register("Alice", "alice@example.com", "+1 555 0101");
        assertEquals(1, service.searchByName("Ali").size());
        assertThrows(ValidationException.class, () -> service.searchByName(" "));
    }
}
