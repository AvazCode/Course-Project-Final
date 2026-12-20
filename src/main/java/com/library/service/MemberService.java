package com.library.service;

import com.library.entity.Member;
import com.library.service.exception.ServiceException;

import java.util.List;

public interface MemberService {

    Member register(String fullName, String email, String phone) throws ServiceException;

    Member updateContacts(long id, String email, String phone) throws ServiceException;

    Member deactivate(long id) throws ServiceException;

    Member findById(long id) throws ServiceException;

    List<Member> findAll() throws ServiceException;

    List<Member> searchByName(String namePart) throws ServiceException;
}
