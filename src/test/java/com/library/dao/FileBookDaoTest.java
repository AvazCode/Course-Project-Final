package com.library.dao;

import com.library.dao.impl.FileBookDao;
import com.library.entity.Book;
import com.library.entity.Genre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileBookDaoTest {

    @TempDir
    Path tempDir;

    private Path file;
    private FileBookDao dao;

    @BeforeEach
    void setUp() {
        file = tempDir.resolve("books.csv");
        dao = new FileBookDao(file);
    }

    private static Book book(String isbn, String title, String author) {
        return new Book(0, isbn, title, author, 2000, Genre.FICTION, 2, 2);
    }

    @Test
    void saveAssignsSequentialIds() throws DaoException {
        assertEquals(1, dao.save(book("1111111111", "A", "X")).getId());
        assertEquals(2, dao.save(book("2222222222", "B", "Y")).getId());
        assertEquals(2, dao.findAll().size());
    }

    @Test
    void dataIsPersistedBetweenInstances() throws DaoException {
        dao.save(book("1111111111", "Title, with comma", "Author \"Nick\""));

        FileBookDao reopened = new FileBookDao(file);
        Book loaded = reopened.findById(1).orElseThrow();
        assertEquals("Title, with comma", loaded.getTitle());
        assertEquals("Author \"Nick\"", loaded.getAuthor());
        assertEquals(2, reopened.save(book("2222222222", "B", "Y")).getId());
    }

    @Test
    void updateReplacesStoredRecord() throws DaoException {
        Book saved = dao.save(book("1111111111", "Old", "X"));
        saved.setTitle("New");
        dao.save(saved);
        assertEquals("New", dao.findById(saved.getId()).orElseThrow().getTitle());
    }

    @Test
    void updateOfUnknownIdFails() {
        Book ghost = new Book(42, "1111111111", "A", "X", 2000, Genre.FICTION, 1, 1);
        assertThrows(DaoException.class, () -> dao.save(ghost));
    }

    @Test
    void returnedObjectsAreCopies() throws DaoException {
        dao.save(book("1111111111", "Original", "X"));
        dao.findById(1).orElseThrow().setTitle("Changed without save");
        assertEquals("Original", dao.findById(1).orElseThrow().getTitle());
    }

    @Test
    void deleteRemovesRecord() throws DaoException {
        dao.save(book("1111111111", "A", "X"));
        assertTrue(dao.deleteById(1));
        assertFalse(dao.deleteById(1));
        assertTrue(dao.findById(1).isEmpty());
    }

    @Test
    void searchMethodsAreCaseInsensitive() throws DaoException {
        dao.save(book("1111111111", "Clean Code", "Robert Martin"));
        dao.save(book("2222222222", "Refactoring", "Martin Fowler"));
        dao.save(book("3333333333", "Dune", "Frank Herbert"));

        List<Book> found = dao.findByKeyword("MARTIN");
        assertEquals(2, found.size());
        assertEquals("Dune", dao.findByIsbn("3333333333").orElseThrow().getTitle());
    }

    @Test
    void corruptedFileCausesDaoException() throws Exception {
        Files.writeString(file, "1,not-enough-fields\n");
        assertThrows(DaoException.class, () -> new FileBookDao(file).findAll());
    }

    @Test
    void commentsAndBlankLinesAreIgnored() throws Exception {
        Files.writeString(file, "# books\n\n5,1111111111,A,X,2000,FICTION,1,1\n");
        FileBookDao reopened = new FileBookDao(file);
        assertEquals(1, reopened.findAll().size());
        assertEquals(6, reopened.save(book("2222222222", "B", "Y")).getId());
    }
}
