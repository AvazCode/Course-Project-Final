package com.library.dao.mapper;

import com.library.entity.Book;
import com.library.entity.Genre;

import java.util.List;

public class BookMapper implements EntityMapper<Book> {

    private static final int FIELD_COUNT = 8;

    @Override
    public List<String> toFields(Book book) {
        return List.of(
                String.valueOf(book.getId()),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                String.valueOf(book.getPublicationYear()),
                book.getGenre().name(),
                String.valueOf(book.getTotalCopies()),
                String.valueOf(book.getAvailableCopies()));
    }

    @Override
    public Book fromFields(List<String> fields) {
        MapperSupport.requireFieldCount(fields, FIELD_COUNT, "book");
        return new Book(
                Long.parseLong(fields.get(0)),
                fields.get(1),
                fields.get(2),
                fields.get(3),
                Integer.parseInt(fields.get(4)),
                Genre.fromName(fields.get(5)).orElse(Genre.OTHER),
                Integer.parseInt(fields.get(6)),
                Integer.parseInt(fields.get(7)));
    }
}
