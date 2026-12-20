package com.library.service;

import com.library.entity.Book;
import com.library.entity.Genre;
import com.library.entity.Loan;
import com.library.service.exception.BusinessRuleException;
import com.library.service.exception.EntityNotFoundException;
import com.library.service.exception.ServiceException;
import com.library.service.exception.ValidationException;
import com.library.service.impl.BookServiceImpl;
import com.library.support.InMemoryBookDao;
import com.library.support.InMemoryLoanDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookServiceImplTest {

    private InMemoryBookDao bookDao;
    private InMemoryLoanDao loanDao;
    private BookService service;

    @BeforeEach
    void setUp() {
        bookDao = new InMemoryBookDao();
        loanDao = new InMemoryLoanDao();
        service = new BookServiceImpl(bookDao, loanDao);
    }

    private static Book newBook(String isbn, int copies) {
        return new Book(0, isbn, "Clean Code", "Robert Martin", 2008, Genre.TECHNOLOGY, copies, 0);
    }

    @Test
    void addedBookHasAllCopiesAvailable() throws ServiceException {
        Book book = service.addBook(newBook("978-0132350884", 3));
        assertEquals(1, book.getId());
        assertEquals("9780132350884", book.getIsbn());
        assertEquals(3, service.findById(1).getAvailableCopies());
    }

    @Test
    void duplicateIsbnIsRejected() throws ServiceException {
        service.addBook(newBook("9780132350884", 1));
        assertThrows(ValidationException.class, () -> service.addBook(newBook("978-0-13-235088-4", 1)));
    }

    @Test
    void unknownBookIsNotFound() {
        assertThrows(EntityNotFoundException.class, () -> service.findById(99));
    }

    @Test
    void updateKeepsBorrowedCopiesInMind() throws Exception {
        Book book = service.addBook(newBook("9780132350884", 3));
        book.setAvailableCopies(1);
        bookDao.save(book);

        Book update = newBook("9780132350884", 4);
        update.setId(book.getId());
        assertEquals(2, service.updateBook(update).getAvailableCopies());

        Book tooFew = newBook("9780132350884", 1);
        tooFew.setId(book.getId());
        assertThrows(BusinessRuleException.class, () -> service.updateBook(tooFew));
    }

    @Test
    void addCopiesIncreasesTotalAndAvailable() throws ServiceException {
        service.addBook(newBook("9780132350884", 1));
        Book book = service.addCopies(1, 2);
        assertEquals(3, book.getTotalCopies());
        assertEquals(3, book.getAvailableCopies());
        assertThrows(ValidationException.class, () -> service.addCopies(1, 0));
    }

    @Test
    void borrowedBookCannotBeRemoved() throws Exception {
        service.addBook(newBook("9780132350884", 1));
        loanDao.save(new Loan(0, 1, 1, LocalDate.now(), LocalDate.now().plusDays(14), null));
        assertThrows(BusinessRuleException.class, () -> service.removeBook(1));
    }

    @Test
    void freeBookIsRemoved() throws ServiceException {
        service.addBook(newBook("9780132350884", 1));
        service.removeBook(1);
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void availableBooksExcludeFullyBorrowedOnes() throws Exception {
        service.addBook(newBook("9780132350884", 1));
        Book second = service.addBook(newBook("9780134685991", 1));
        second.setAvailableCopies(0);
        bookDao.save(second);
        assertEquals(1, service.findAvailable().size());
    }

    @Test
    void storageFailureIsWrappedIntoServiceException() {
        bookDao.setFailing(true);
        ServiceException e = assertThrows(ServiceException.class, () -> service.findAll());
        assertTrue(e.getMessage().contains("simulated storage failure"));
    }
}
