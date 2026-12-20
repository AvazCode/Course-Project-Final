package com.library.support;

import com.library.dao.BookDao;
import com.library.dao.DaoException;
import com.library.entity.Book;

import java.util.List;
import java.util.Optional;

public class InMemoryBookDao extends InMemoryDao<Book> implements BookDao {

    public InMemoryBookDao() {
        super(b -> new Book(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublicationYear(),
                b.getGenre(), b.getTotalCopies(), b.getAvailableCopies()));
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) throws DaoException {
        return filter(b -> b.getIsbn().equals(isbn)).stream().findFirst();
    }

    @Override
    public List<Book> findByKeyword(String keyword) throws DaoException {
        return filter(b -> b.getTitle().contains(keyword) || b.getAuthor().contains(keyword));
    }
}
