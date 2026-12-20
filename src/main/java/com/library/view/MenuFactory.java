package com.library.view;

import com.library.controller.command.CommandName;
import com.library.controller.command.Parameters;

import java.util.List;

/**
 * Describes the structure of the console menu.
 */
public final class MenuFactory {

    private static final InputField ID = new InputField(Parameters.ID, "ID");
    private static final InputField BOOK_ID = new InputField(Parameters.BOOK_ID, "Book ID");
    private static final InputField MEMBER_ID = new InputField(Parameters.MEMBER_ID, "Member ID");
    private static final InputField LOAN_ID = new InputField(Parameters.LOAN_ID, "Loan ID");
    private static final InputField EMAIL = new InputField(Parameters.EMAIL, "Email");
    private static final InputField PHONE = new InputField(Parameters.PHONE, "Phone (e.g. +998 90 123-45-67)");
    private static final InputField[] BOOK_FIELDS = {
            new InputField(Parameters.ISBN, "ISBN (10 or 13 digits)"),
            new InputField(Parameters.TITLE, "Title"),
            new InputField(Parameters.AUTHOR, "Author"),
            new InputField(Parameters.YEAR, "Publication year"),
            new InputField(Parameters.GENRE, "Genre (FICTION, SCIENCE, HISTORY, TECHNOLOGY, CHILDREN, OTHER)"),
            new InputField(Parameters.COPIES, "Number of copies")
    };

    private MenuFactory() {
    }

    public static List<MenuSection> createMainMenu() {
        return List.of(booksSection(), membersSection(), loansSection(), reportsSection());
    }

    private static MenuSection booksSection() {
        InputField[] updateFields = new InputField[BOOK_FIELDS.length + 1];
        updateFields[0] = ID;
        System.arraycopy(BOOK_FIELDS, 0, updateFields, 1, BOOK_FIELDS.length);
        return new MenuSection("Books", List.of(
                new MenuItem("Show all books", CommandName.LIST_BOOKS),
                new MenuItem("Show available books", CommandName.LIST_AVAILABLE_BOOKS),
                new MenuItem("Search by title or author", CommandName.SEARCH_BOOKS,
                        new InputField(Parameters.KEYWORD, "Keyword")),
                new MenuItem("Add a book", CommandName.ADD_BOOK, BOOK_FIELDS),
                new MenuItem("Edit a book", CommandName.UPDATE_BOOK, updateFields),
                new MenuItem("Add copies", CommandName.ADD_COPIES,
                        ID, new InputField(Parameters.COPIES, "Copies to add")),
                new MenuItem("Remove a book", CommandName.REMOVE_BOOK, ID)));
    }

    private static MenuSection membersSection() {
        return new MenuSection("Members", List.of(
                new MenuItem("Show all members", CommandName.LIST_MEMBERS),
                new MenuItem("Search by name", CommandName.SEARCH_MEMBERS,
                        new InputField(Parameters.NAME, "Name or part of it")),
                new MenuItem("Register a member", CommandName.REGISTER_MEMBER,
                        new InputField(Parameters.NAME, "Full name"), EMAIL, PHONE),
                new MenuItem("Update contacts", CommandName.UPDATE_MEMBER, ID, EMAIL, PHONE),
                new MenuItem("Deactivate a member", CommandName.DEACTIVATE_MEMBER, ID)));
    }

    private static MenuSection loansSection() {
        return new MenuSection("Loans", List.of(
                new MenuItem("Issue a book", CommandName.ISSUE_BOOK, BOOK_ID, MEMBER_ID),
                new MenuItem("Return a book", CommandName.RETURN_BOOK, LOAN_ID),
                new MenuItem("Extend a loan", CommandName.EXTEND_LOAN, LOAN_ID),
                new MenuItem("Show active loans", CommandName.LIST_ACTIVE_LOANS),
                new MenuItem("Show overdue loans", CommandName.LIST_OVERDUE_LOANS),
                new MenuItem("Loan history of a member", CommandName.MEMBER_LOANS, MEMBER_ID)));
    }

    private static MenuSection reportsSection() {
        return new MenuSection("Reports", List.of(
                new MenuItem("Library statistics", CommandName.STATISTICS),
                new MenuItem("Most popular books", CommandName.POPULAR_BOOKS,
                        new InputField(Parameters.LIMIT, "How many books to show"))));
    }
}
