package com.library.entity;

/**
 * A book title held by the library. One book can have several physical copies.
 */
public class Book extends BaseEntity {

    private String isbn;
    private String title;
    private String author;
    private int publicationYear;
    private Genre genre;
    private int totalCopies;
    private int availableCopies;

    public Book() {
    }

    public Book(long id, String isbn, String title, String author, int publicationYear,
                Genre genre, int totalCopies, int availableCopies) {
        super(id);
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public int getBorrowedCopies() {
        return totalCopies - availableCopies;
    }

    @Override
    public String toString() {
        return "Book{id=" + getId() + ", isbn='" + isbn + "', title='" + title + "', author='" + author
                + "', year=" + publicationYear + ", genre=" + genre
                + ", copies=" + availableCopies + "/" + totalCopies + '}';
    }
}
