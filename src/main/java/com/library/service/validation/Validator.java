package com.library.service.validation;

import com.library.entity.Book;
import com.library.service.exception.ValidationException;

import java.time.Year;
import java.util.regex.Pattern;

/**
 * Validation rules for user supplied data.
 */
public final class Validator {

    public static final int MIN_PUBLICATION_YEAR = 1450;
    public static final int MAX_TEXT_LENGTH = 200;

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ()-]{5,20}$");
    private static final Pattern ISBN = Pattern.compile("^(97[89])?\\d{9}[\\dXx]$");

    private Validator() {
    }

    public static String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " must not be empty");
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            throw new ValidationException(fieldName + " must not be longer than " + MAX_TEXT_LENGTH + " characters");
        }
        return trimmed;
    }

    public static String requireEmail(String email) throws ValidationException {
        String value = requireText(email, "Email");
        if (!EMAIL.matcher(value).matches()) {
            throw new ValidationException("Email '" + value + "' has invalid format");
        }
        return value.toLowerCase();
    }

    public static String requirePhone(String phone) throws ValidationException {
        String value = requireText(phone, "Phone");
        if (!PHONE.matcher(value).matches()) {
            throw new ValidationException("Phone '" + value + "' has invalid format");
        }
        return value;
    }

    /**
     * Accepts ISBN-10 or ISBN-13, hyphens and spaces are ignored.
     *
     * @return normalized ISBN containing digits only (and a trailing X for ISBN-10)
     */
    public static String requireIsbn(String isbn) throws ValidationException {
        String value = requireText(isbn, "ISBN").replace("-", "").replace(" ", "").toUpperCase();
        if (!ISBN.matcher(value).matches()) {
            throw new ValidationException("ISBN '" + isbn + "' must contain 10 or 13 digits");
        }
        return value;
    }

    public static void requirePositive(int value, String fieldName) throws ValidationException {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero");
        }
    }

    public static void requireValidBook(Book book) throws ValidationException {
        if (book == null) {
            throw new ValidationException("Book must not be null");
        }
        book.setIsbn(requireIsbn(book.getIsbn()));
        book.setTitle(requireText(book.getTitle(), "Title"));
        book.setAuthor(requireText(book.getAuthor(), "Author"));
        int currentYear = Year.now().getValue();
        if (book.getPublicationYear() < MIN_PUBLICATION_YEAR || book.getPublicationYear() > currentYear) {
            throw new ValidationException("Publication year must be between " + MIN_PUBLICATION_YEAR
                    + " and " + currentYear);
        }
        if (book.getGenre() == null) {
            throw new ValidationException("Genre must be specified");
        }
        requirePositive(book.getTotalCopies(), "Number of copies");
    }
}
