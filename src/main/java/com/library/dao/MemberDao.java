package com.library.dao;

import com.library.entity.Member;

import java.util.List;
import java.util.Optional;

public interface MemberDao extends GenericDao<Member> {

    Optional<Member> findByEmail(String email) throws DaoException;

    List<Member> findByName(String namePart) throws DaoException;
}
