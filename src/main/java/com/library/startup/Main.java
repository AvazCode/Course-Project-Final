package com.library.startup;

import com.library.service.exception.ServiceException;
import com.library.view.ConsoleView;
import com.library.view.MenuFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Application entry point: loads configuration, builds the object graph and starts the console UI.
 */
public final class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) {
        LoggingConfigurer.configure();
        AppConfig config = AppConfig.load();
        ApplicationContext context = new ApplicationContext(config, Clock.systemDefaultZone());

        if (config.isDemoDataEnabled()) {
            loadDemoData(context);
        }

        BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new ConsoleView(context.getController(), MenuFactory.createMainMenu(), input, System.out).run();
        LOGGER.info("Application stopped");
    }

    private static void loadDemoData(ApplicationContext context) {
        DemoDataInitializer initializer = new DemoDataInitializer(
                context.getBookService(), context.getMemberService(), context.getLoanService());
        try {
            if (initializer.initializeIfEmpty()) {
                System.out.println("Sample data was created in the data directory.");
            }
        } catch (ServiceException e) {
            LOGGER.log(Level.WARNING, "Demo data could not be created", e);
            System.out.println("Warning: sample data could not be created: " + e.getMessage());
        }
    }
}
