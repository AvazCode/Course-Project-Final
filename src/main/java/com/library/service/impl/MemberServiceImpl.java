package com.library.service.impl;

import com.library.dao.LoanDao;
import com.library.dao.MemberDao;
import com.library.entity.Member;
import com.library.service.MemberService;
import com.library.service.exception.BusinessRuleException;
import com.library.service.exception.EntityNotFoundException;
import com.library.service.exception.ServiceException;
import com.library.service.exception.ValidationException;
import com.library.service.validation.Validator;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MemberServiceImpl extends AbstractService implements MemberService {

    private static final String ENTITY_NAME = "Member";

    private final MemberDao memberDao;
    private final LoanDao loanDao;
    private final Clock clock;

    public MemberServiceImpl(MemberDao memberDao, LoanDao loanDao, Clock clock) {
        this.memberDao = memberDao;
        this.loanDao = loanDao;
        this.clock = clock;
    }

    @Override
    public Member register(String fullName, String email, String phone) throws ServiceException {
        String name = Validator.requireText(fullName, "Full name");
        String validEmail = Validator.requireEmail(email);
        String validPhone = Validator.requirePhone(phone);
        ensureEmailIsFree(validEmail, 0);
        Member member = new Member(0, name, validEmail, validPhone, LocalDate.now(clock), true);
        return withDao(() -> memberDao.save(member));
    }

    @Override
    public Member updateContacts(long id, String email, String phone) throws ServiceException {
        Member member = findById(id);
        String validEmail = Validator.requireEmail(email);
        String validPhone = Validator.requirePhone(phone);
        ensureEmailIsFree(validEmail, id);
        member.setEmail(validEmail);
        member.setPhone(validPhone);
        return withDao(() -> memberDao.save(member));
    }

    @Override
    public Member deactivate(long id) throws ServiceException {
        Member member = findById(id);
        if (!member.isActive()) {
            throw new BusinessRuleException("Member " + member.getFullName() + " is already inactive");
        }
        boolean hasOpenLoans = withDao(() -> loanDao.findByMemberId(id)).stream()
                .anyMatch(loan -> !loan.isReturned());
        if (hasOpenLoans) {
            throw new BusinessRuleException("Member " + member.getFullName()
                    + " must return all books before deactivation");
        }
        member.setActive(false);
        return withDao(() -> memberDao.save(member));
    }

    @Override
    public Member findById(long id) throws ServiceException {
        return withDao(() -> memberDao.findById(id))
                .orElseThrow(() -> new EntityNotFoundException(ENTITY_NAME, id));
    }

    @Override
    public List<Member> findAll() throws ServiceException {
        return withDao(memberDao::findAll);
    }

    @Override
    public List<Member> searchByName(String namePart) throws ServiceException {
        String text = Validator.requireText(namePart, "Name");
        return withDao(() -> memberDao.findByName(text));
    }

    private void ensureEmailIsFree(String email, long ownId) throws ServiceException {
        Optional<Member> sameEmail = withDao(() -> memberDao.findByEmail(email));
        if (sameEmail.isPresent() && sameEmail.get().getId() != ownId) {
            throw new ValidationException("Email " + email + " is already registered");
        }
    }
}
