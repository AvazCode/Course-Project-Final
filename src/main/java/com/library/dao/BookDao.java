package com.library.dao;

import com.library.entity.Book;

import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book> {

    Optional<Book> findByIsbn(String isbn) throws DaoException;

    /**
     * Case-insensitive search in the title and the author name.
     */
    List<Book> findByKeyword(String keyword) throws DaoException;
}
