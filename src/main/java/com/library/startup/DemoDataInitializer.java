package com.library.startup;

import com.library.entity.Book;
import com.library.entity.Genre;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.service.exception.ServiceException;

import java.util.List;

/**
 * Fills an empty library with sample books, members and loans so the application can be demonstrated at once.
 */
public class DemoDataInitializer {

    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;

    public DemoDataInitializer(BookService bookService, MemberService memberService, LoanService loanService) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.loanService = loanService;
    }

    /**
     * @return true if data was created, false if the library already had books
     */
    public boolean initializeIfEmpty() throws ServiceException {
        if (!bookService.findAll().isEmpty()) {
            return false;
        }
        List<Book> books = List.of(
                new Book(0, "9780134685991", "Effective Java", "Joshua Bloch", 2018, Genre.TECHNOLOGY, 3, 0),
                new Book(0, "9780132350884", "Clean Code", "Robert C. Martin", 2008, Genre.TECHNOLOGY, 2, 0),
                new Book(0, "9780201633610", "Design Patterns", "Erich Gamma", 1994, Genre.TECHNOLOGY, 2, 0),
                new Book(0, "9780061120084", "To Kill a Mockingbird", "Harper Lee", 1960, Genre.FICTION, 4, 0),
                new Book(0, "9780451524935", "1984", "George Orwell", 1949, Genre.FICTION, 3, 0),
                new Book(0, "9780553380163", "A Brief History of Time", "Stephen Hawking", 1998, Genre.SCIENCE, 2, 0),
                new Book(0, "9780062316097", "Sapiens", "Yuval Noah Harari", 2015, Genre.HISTORY, 2, 0),
                new Book(0, "9780439708180", "Harry Potter and the Sorcerer's Stone", "J. K. Rowling", 1998,
                        Genre.CHILDREN, 5, 0));
        for (Book book : books) {
            bookService.addBook(book);
        }
        long alice = memberService.register("Alice Johnson", "alice@example.com", "+1 555 0101").getId();
        long bob = memberService.register("Bob Smith", "bob@example.com", "+1 555 0102").getId();
        memberService.register("Carol White", "carol@example.com", "+1 555 0103");

        loanService.issueBook(books.get(0).getId(), alice);
        loanService.issueBook(books.get(4).getId(), alice);
        loanService.issueBook(books.get(0).getId(), bob);
        return true;
    }
}
