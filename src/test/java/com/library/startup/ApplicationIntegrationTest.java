package com.library.startup;

import com.library.controller.Controller;
import com.library.controller.Request;
import com.library.controller.Response;
import com.library.controller.command.Parameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Wires all real layers together on a temporary data directory and runs a full scenario.
 */
class ApplicationIntegrationTest {

    @TempDir
    Path dataDir;

    private ApplicationContext context;
    private Controller controller;

    @BeforeEach
    void setUp() {
        Properties properties = new Properties();
        properties.setProperty("data.directory", dataDir.toString());
        properties.setProperty("loan.period.days", "7");
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T10:00:00Z"), ZoneOffset.UTC);
        context = new ApplicationContext(AppConfig.of(properties), clock);
        controller = context.getController();
    }

    @Test
    void fullLendingScenario() {
        Response added = controller.handle(new Request("ADD_BOOK", Map.of(
                Parameters.ISBN, "9780134685991", Parameters.TITLE, "Effective Java",
                Parameters.AUTHOR, "Joshua Bloch", Parameters.YEAR, "2018",
                Parameters.GENRE, "technology", Parameters.COPIES, "1")));
        assertTrue(added.isSuccess(), added.getMessage());

        Response registered = controller.handle(new Request("REGISTER_MEMBER", Map.of(
                Parameters.NAME, "Alice", Parameters.EMAIL, "alice@example.com", Parameters.PHONE, "+1 555 0101")));
        assertTrue(registered.isSuccess(), registered.getMessage());

        Response issued = controller.handle(new Request("ISSUE_BOOK",
                Map.of(Parameters.BOOK_ID, "1", Parameters.MEMBER_ID, "1")));
        assertTrue(issued.getMessage().contains("due 2026-06-08"), issued.getMessage());

        Response available = controller.handle(Request.of("LIST_AVAILABLE_BOOKS"));
        assertEquals(0, available.getRows().size());

        Response returned = controller.handle(new Request("RETURN_BOOK", Map.of(Parameters.LOAN_ID, "1")));
        assertTrue(returned.getMessage().contains("no fine"), returned.getMessage());

        Response history = controller.handle(new Request("MEMBER_LOANS", Map.of(Parameters.MEMBER_ID, "1")));
        assertEquals("RETURNED", history.getRows().get(0).get(6));

        assertTrue(Files.exists(dataDir.resolve("books.csv")));
        assertTrue(Files.exists(dataDir.resolve("loans.csv")));
    }

    @Test
    void invalidInputIsReportedNotThrown() {
        Response response = controller.handle(new Request("ISSUE_BOOK",
                Map.of(Parameters.BOOK_ID, "abc", Parameters.MEMBER_ID, "1")));
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().startsWith("Invalid input"));
    }

    @Test
    void demoDataIsCreatedOnlyOnce() throws Exception {
        DemoDataInitializer initializer = new DemoDataInitializer(
                context.getBookService(), context.getMemberService(), context.getLoanService());
        assertTrue(initializer.initializeIfEmpty());
        assertFalse(initializer.initializeIfEmpty());
        assertEquals(8, context.getBookService().findAll().size());
        assertEquals(3, context.getLoanService().findActiveLoans().size());
    }

    @Test
    void configurationHasSensibleDefaults() {
        AppConfig defaults = AppConfig.of(new Properties());
        assertEquals(14, defaults.getLoanPeriodDays());
        assertEquals(5, defaults.getMaxActiveLoans());
        assertFalse(defaults.isDemoDataEnabled());
    }
}
