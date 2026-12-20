package com.library.dao.impl;

import com.library.dao.DaoException;
import com.library.dao.MemberDao;
import com.library.dao.mapper.MemberMapper;
import com.library.entity.Member;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class FileMemberDao extends AbstractFileDao<Member> implements MemberDao {

    public FileMemberDao(Path file) {
        super(file, new MemberMapper());
    }

    @Override
    public Optional<Member> findByEmail(String email) throws DaoException {
        return findBy(member -> member.getEmail().equalsIgnoreCase(email)).stream().findFirst();
    }

    @Override
    public List<Member> findByName(String namePart) throws DaoException {
        String needle = namePart.toLowerCase(Locale.ROOT);
        return findBy(member -> member.getFullName().toLowerCase(Locale.ROOT).contains(needle));
    }
}
