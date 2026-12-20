package com.library.service;

import com.library.entity.Book;
import com.library.service.exception.ServiceException;

import java.util.List;

public interface BookService {

    Book addBook(Book book) throws ServiceException;

    Book updateBook(Book book) throws ServiceException;

    void removeBook(long id) throws ServiceException;

    Book addCopies(long id, int copies) throws ServiceException;

    Book findById(long id) throws ServiceException;

    List<Book> findAll() throws ServiceException;

    List<Book> search(String keyword) throws ServiceException;

    List<Book> findAvailable() throws ServiceException;
}
