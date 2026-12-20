package com.library.service.impl;

import com.library.dao.BookDao;
import com.library.dao.LoanDao;
import com.library.entity.Book;
import com.library.service.BookService;
import com.library.service.exception.BusinessRuleException;
import com.library.service.exception.EntityNotFoundException;
import com.library.service.exception.ServiceException;
import com.library.service.exception.ValidationException;
import com.library.service.validation.Validator;

import java.util.List;
import java.util.Optional;

public class BookServiceImpl extends AbstractService implements BookService {

    private static final String ENTITY_NAME = "Book";

    private final BookDao bookDao;
    private final LoanDao loanDao;

    public BookServiceImpl(BookDao bookDao, LoanDao loanDao) {
        this.bookDao = bookDao;
        this.loanDao = loanDao;
    }

    @Override
    public Book addBook(Book book) throws ServiceException {
        Validator.requireValidBook(book);
        ensureIsbnIsFree(book.getIsbn(), 0);
        book.setId(0);
        book.setAvailableCopies(book.getTotalCopies());
        return withDao(() -> bookDao.save(book));
    }

    @Override
    public Book updateBook(Book book) throws ServiceException {
        Validator.requireValidBook(book);
        Book existing = findById(book.getId());
        ensureIsbnIsFree(book.getIsbn(), book.getId());
        int borrowed = existing.getBorrowedCopies();
        if (book.getTotalCopies() < borrowed) {
            throw new BusinessRuleException("Cannot set " + book.getTotalCopies() + " copies: "
                    + borrowed + " copies are currently borrowed");
        }
        book.setAvailableCopies(book.getTotalCopies() - borrowed);
        return withDao(() -> bookDao.save(book));
    }

    @Override
    public void removeBook(long id) throws ServiceException {
        Book book = findById(id);
        boolean hasOpenLoans = withDao(() -> loanDao.findByBookId(id)).stream()
                .anyMatch(loan -> !loan.isReturned());
        if (hasOpenLoans) {
            throw new BusinessRuleException("Book '" + book.getTitle() + "' cannot be removed while it is borrowed");
        }
        withDao(() -> bookDao.deleteById(id));
    }

    @Override
    public Book addCopies(long id, int copies) throws ServiceException {
        Validator.requirePositive(copies, "Number of copies");
        Book book = findById(id);
        book.setTotalCopies(book.getTotalCopies() + copies);
        book.setAvailableCopies(book.getAvailableCopies() + copies);
        return withDao(() -> bookDao.save(book));
    }

    @Override
    public Book findById(long id) throws ServiceException {
        return withDao(() -> bookDao.findById(id))
                .orElseThrow(() -> new EntityNotFoundException(ENTITY_NAME, id));
    }

    @Override
    public List<Book> findAll() throws ServiceException {
        return withDao(bookDao::findAll);
    }

    @Override
    public List<Book> search(String keyword) throws ServiceException {
        String text = Validator.requireText(keyword, "Search keyword");
        return withDao(() -> bookDao.findByKeyword(text));
    }

    @Override
    public List<Book> findAvailable() throws ServiceException {
        return findAll().stream().filter(Book::isAvailable).toList();
    }

    private void ensureIsbnIsFree(String isbn, long ownId) throws ServiceException {
        Optional<Book> sameIsbn = withDao(() -> bookDao.findByIsbn(isbn));
        if (sameIsbn.isPresent() && sameIsbn.get().getId() != ownId) {
            throw new ValidationException("A book with ISBN " + isbn + " already exists (id "
                    + sameIsbn.get().getId() + ")");
        }
    }
}
