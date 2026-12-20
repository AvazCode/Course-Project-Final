package com.library.view;

import com.library.controller.Controller;
import com.library.controller.Request;
import com.library.controller.Response;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Text user interface. Reads user input, builds requests for the controller and prints responses.
 */
public class ConsoleView {

    private static final String EXIT_OPTION = "0";
    private static final String CANCEL_INPUT = "!";

    private final Controller controller;
    private final List<MenuSection> menu;
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleView(Controller controller, List<MenuSection> menu, BufferedReader in, PrintStream out) {
        this.controller = controller;
        this.menu = List.copyOf(menu);
        this.in = in;
        this.out = out;
    }

    /**
     * Runs the main loop until the user chooses to exit or the input ends.
     */
    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            out.println();
            out.println("===== MAIN MENU =====");
            for (int i = 0; i < menu.size(); i++) {
                out.println((i + 1) + ". " + menu.get(i).title());
            }
            out.println(EXIT_OPTION + ". Exit");
            Optional<Integer> choice = readChoice(menu.size());
            if (choice.isEmpty()) {
                running = false;
            } else if (choice.get() > 0) {
                running = showSection(menu.get(choice.get() - 1));
            }
        }
        out.println("Thank you for using Library Management System. Goodbye!");
    }

    private void printBanner() {
        out.println("==============================================");
        out.println("        LIBRARY MANAGEMENT SYSTEM v1.0        ");
        out.println("==============================================");
        out.println("Manage the book catalogue, members and loans.");
        out.println("Tip: type '" + CANCEL_INPUT + "' while entering data to cancel the operation.");
    }

    /**
     * @return false if the input stream ended and the application must stop
     */
    private boolean showSection(MenuSection section) {
        while (true) {
            out.println();
            out.println("----- " + section.title().toUpperCase() + " -----");
            List<MenuItem> items = section.items();
            for (int i = 0; i < items.size(); i++) {
                out.println((i + 1) + ". " + items.get(i).label());
            }
            out.println(EXIT_OPTION + ". Back");
            Optional<Integer> choice = readChoice(items.size());
            if (choice.isEmpty()) {
                return false;
            }
            if (choice.get() == 0) {
                return true;
            }
            execute(items.get(choice.get() - 1));
        }
    }

    private void execute(MenuItem item) {
        Map<String, String> parameters = new LinkedHashMap<>();
        for (InputField field : item.fields()) {
            Optional<String> value = readLine(field.prompt() + ": ");
            if (value.isEmpty() || CANCEL_INPUT.equals(value.get().trim())) {
                out.println("Operation cancelled.");
                return;
            }
            parameters.put(field.key(), value.get());
        }
        print(controller.handle(new Request(item.command().name(), parameters)));
    }

    private void print(Response response) {
        out.println();
        out.println(response.isSuccess() ? response.getMessage() : "[ERROR] " + response.getMessage());
        if (response.hasTable()) {
            out.print(TableRenderer.render(response.getHeaders(), response.getRows()));
        }
    }

    /**
     * Reads a menu option between 0 and max. Repeats until the input is valid.
     *
     * @return chosen option, or empty if the input stream ended
     */
    private Optional<Integer> readChoice(int max) {
        while (true) {
            Optional<String> line = readLine("Choose an option: ");
            if (line.isEmpty()) {
                return Optional.empty();
            }
            try {
                int choice = Integer.parseInt(line.get().trim());
                if (choice >= 0 && choice <= max) {
                    return Optional.of(choice);
                }
            } catch (NumberFormatException e) {
                // handled below: the same message is shown for any invalid option
            }
            out.println("Please enter a number from 0 to " + max + ".");
        }
    }

    private Optional<String> readLine(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return Optional.ofNullable(in.readLine());
        } catch (IOException e) {
            out.println("Cannot read input: " + e.getMessage());
            return Optional.empty();
        }
    }
}
