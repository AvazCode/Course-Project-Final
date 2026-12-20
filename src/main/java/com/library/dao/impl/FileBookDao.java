package com.library.dao.impl;

import com.library.dao.BookDao;
import com.library.dao.DaoException;
import com.library.dao.mapper.BookMapper;
import com.library.entity.Book;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class FileBookDao extends AbstractFileDao<Book> implements BookDao {

    public FileBookDao(Path file) {
        super(file, new BookMapper());
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) throws DaoException {
        return findBy(book -> book.getIsbn().equalsIgnoreCase(isbn)).stream().findFirst();
    }

    @Override
    public List<Book> findByKeyword(String keyword) throws DaoException {
        String needle = keyword.toLowerCase(Locale.ROOT);
        return findBy(book -> book.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                || book.getAuthor().toLowerCase(Locale.ROOT).contains(needle));
    }
}
