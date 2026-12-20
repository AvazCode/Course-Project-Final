package com.library.controller.command.impl;

import com.library.controller.Response;
import com.library.controller.command.CommandModule;
import com.library.controller.command.CommandName;
import com.library.controller.command.CommandProvider;
import com.library.controller.command.InvalidParameterException;
import com.library.controller.command.Parameters;
import com.library.entity.Book;
import com.library.service.BookService;

import java.util.List;
import java.util.Map;

/**
 * Commands for managing the book catalogue.
 */
public class BookCommands implements CommandModule {

    private static final List<String> HEADERS =
            List.of("ID", "ISBN", "Title", "Author", "Year", "Genre", "Available");

    private final BookService bookService;

    public BookCommands(BookService bookService) {
        this.bookService = bookService;
    }

    @Override
    public void registerCommands(CommandProvider provider) {
        provider.register(CommandName.LIST_BOOKS, p -> toTable("All books", bookService.findAll()))
                .register(CommandName.LIST_AVAILABLE_BOOKS,
                        p -> toTable("Books available for loan", bookService.findAvailable()))
                .register(CommandName.SEARCH_BOOKS, p -> toTable("Search results",
                        bookService.search(Parameters.getString(p, Parameters.KEYWORD))))
                .register(CommandName.ADD_BOOK, p -> {
                    Book book = bookService.addBook(readBook(p, 0));
                    return Response.success("Book added with id " + book.getId() + ": " + book.getTitle());
                })
                .register(CommandName.UPDATE_BOOK, p -> {
                    Book book = bookService.updateBook(readBook(p, Parameters.getLong(p, Parameters.ID)));
                    return Response.success("Book " + book.getId() + " updated");
                })
                .register(CommandName.ADD_COPIES, p -> {
                    Book book = bookService.addCopies(Parameters.getLong(p, Parameters.ID),
                            Parameters.getInt(p, Parameters.COPIES));
                    return Response.success("'" + book.getTitle() + "' now has " + book.getTotalCopies() + " copies");
                })
                .register(CommandName.REMOVE_BOOK, p -> {
                    long id = Parameters.getLong(p, Parameters.ID);
                    bookService.removeBook(id);
                    return Response.success("Book " + id + " removed");
                });
    }

    private static Book readBook(Map<String, String> p, long id) throws InvalidParameterException {
        return new Book(id,
                Parameters.getString(p, Parameters.ISBN),
                Parameters.getString(p, Parameters.TITLE),
                Parameters.getString(p, Parameters.AUTHOR),
                Parameters.getInt(p, Parameters.YEAR),
                Parameters.getGenre(p, Parameters.GENRE),
                Parameters.getInt(p, Parameters.COPIES),
                0);
    }

    private static Response toTable(String title, List<Book> books) {
        List<List<String>> rows = books.stream()
                .map(book -> List.of(
                        String.valueOf(book.getId()),
                        book.getIsbn(),
                        book.getTitle(),
                        book.getAuthor(),
                        String.valueOf(book.getPublicationYear()),
                        book.getGenre().name(),
                        book.getAvailableCopies() + "/" + book.getTotalCopies()))
                .toList();
        return Response.table(title + " (" + rows.size() + ")", HEADERS, rows);
    }
}
