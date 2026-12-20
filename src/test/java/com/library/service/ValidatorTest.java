package com.library.service;

import com.library.entity.Book;
import com.library.entity.Genre;
import com.library.service.exception.ValidationException;
import com.library.service.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatorTest {

    @Test
    void textIsTrimmed() throws ValidationException {
        assertEquals("abc", Validator.requireText("  abc ", "Field"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void blankTextIsRejected(String value) {
        assertThrows(ValidationException.class, () -> Validator.requireText(value, "Field"));
    }

    @Test
    void tooLongTextIsRejected() {
        String longText = "x".repeat(Validator.MAX_TEXT_LENGTH + 1);
        assertThrows(ValidationException.class, () -> Validator.requireText(longText, "Field"));
    }

    @Test
    void isbnIsNormalized() throws ValidationException {
        assertEquals("9780134685991", Validator.requireIsbn("978-0-13-468599-1"));
        assertEquals("080442957X", Validator.requireIsbn("0-8044-2957-x"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "abcdefghij", "12345678901234"})
    void invalidIsbnIsRejected(String isbn) {
        assertThrows(ValidationException.class, () -> Validator.requireIsbn(isbn));
    }

    @Test
    void emailIsLowerCased() throws ValidationException {
        assertEquals("john.doe@mail.com", Validator.requireEmail("John.Doe@Mail.com"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"plainaddress", "a@b", "@mail.com", "a b@mail.com"})
    void invalidEmailIsRejected(String email) {
        assertThrows(ValidationException.class, () -> Validator.requireEmail(email));
    }

    @Test
    void invalidPhoneIsRejected() {
        assertThrows(ValidationException.class, () -> Validator.requirePhone("call me"));
    }

    @Test
    void bookWithFuturePublicationYearIsRejected() {
        Book book = new Book(0, "1234567890", "T", "A", 3000, Genre.OTHER, 1, 0);
        assertThrows(ValidationException.class, () -> Validator.requireValidBook(book));
    }

    @Test
    void bookWithoutCopiesIsRejected() {
        Book book = new Book(0, "1234567890", "T", "A", 2000, Genre.OTHER, 0, 0);
        assertThrows(ValidationException.class, () -> Validator.requireValidBook(book));
    }
}
