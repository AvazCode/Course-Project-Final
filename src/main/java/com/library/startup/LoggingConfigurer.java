package com.library.startup;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Sends log records to a file so technical messages do not mix with the console user interface.
 */
final class LoggingConfigurer {

    private static final String LOG_FILE = "library.log";

    private LoggingConfigurer() {
    }

    static void configure() {
        Logger root = Logger.getLogger("");
        for (Handler handler : root.getHandlers()) {
            root.removeHandler(handler);
        }
        try {
            FileHandler fileHandler = new FileHandler(LOG_FILE, true);
            fileHandler.setFormatter(new SimpleFormatter());
            root.addHandler(fileHandler);
            root.setLevel(Level.INFO);
        } catch (IOException e) {
            System.err.println("Warning: cannot create log file " + LOG_FILE + ": " + e.getMessage());
            root.setLevel(Level.OFF);
        }
    }
}
