package com.library.view;

import com.library.controller.Request;
import com.library.controller.Response;
import com.library.controller.command.CommandName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleViewTest {

    private final List<Request> requests = new ArrayList<>();
    private final List<MenuSection> menu = List.of(new MenuSection("Books", List.of(
            new MenuItem("Show all", CommandName.LIST_BOOKS),
            new MenuItem("Remove", CommandName.REMOVE_BOOK, new InputField("id", "ID")))));

    private String run(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ConsoleView view = new ConsoleView(request -> {
            requests.add(request);
            return request.command().equals("LIST_BOOKS")
                    ? Response.table("All books", List.of("ID"), List.of(List.of("1")))
                    : Response.error("Book not found");
        }, menu, new BufferedReader(new StringReader(input)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8));
        view.run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void selectedCommandIsSentToController() {
        String output = run("1\n1\n0\n0\n");
        assertEquals(1, requests.size());
        assertEquals("LIST_BOOKS", requests.get(0).command());
        assertTrue(output.contains("All books"));
        assertTrue(output.contains("Goodbye"));
    }

    @Test
    void enteredParametersAreCollected() {
        String output = run("1\n2\n15\n0\n0\n");
        assertEquals("15", requests.get(0).parameters().get("id"));
        assertTrue(output.contains("[ERROR] Book not found"));
    }

    @Test
    void invalidOptionIsRequestedAgain() {
        String output = run("abc\n9\n0\n");
        assertTrue(output.contains("Please enter a number from 0 to 1."));
        assertTrue(requests.isEmpty());
    }

    @Test
    void inputCanBeCancelled() {
        String output = run("1\n2\n!\n0\n0\n");
        assertTrue(output.contains("Operation cancelled."));
        assertTrue(requests.isEmpty());
    }

    @Test
    void endOfInputStopsApplication() {
        String output = run("1\n");
        assertTrue(output.contains("Goodbye"));
    }
}
