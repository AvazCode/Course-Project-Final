package com.library.support;

import com.library.dao.DaoException;
import com.library.dao.MemberDao;
import com.library.entity.Member;

import java.util.List;
import java.util.Optional;

public class InMemoryMemberDao extends InMemoryDao<Member> implements MemberDao {

    public InMemoryMemberDao() {
        super(m -> new Member(m.getId(), m.getFullName(), m.getEmail(), m.getPhone(),
                m.getRegistrationDate(), m.isActive()));
    }

    @Override
    public Optional<Member> findByEmail(String email) throws DaoException {
        return filter(m -> m.getEmail().equals(email)).stream().findFirst();
    }

    @Override
    public List<Member> findByName(String namePart) throws DaoException {
        return filter(m -> m.getFullName().contains(namePart));
    }
}
