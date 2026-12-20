package com.library.controller;

import com.library.controller.command.Command;
import com.library.controller.command.CommandName;
import com.library.controller.command.CommandProvider;
import com.library.controller.command.InvalidParameterException;
import com.library.service.exception.BusinessRuleException;
import com.library.service.exception.EntityNotFoundException;
import com.library.service.exception.ServiceException;
import com.library.service.exception.ValidationException;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Finds the command for a request, runs it and converts exceptions into user friendly messages.
 */
public class FrontController implements Controller {

    private static final Logger LOGGER = Logger.getLogger(FrontController.class.getName());

    private final CommandProvider provider;

    public FrontController(CommandProvider provider) {
        this.provider = provider;
    }

    @Override
    public Response handle(Request request) {
        Optional<CommandName> name = CommandName.fromString(request.command());
        if (name.isEmpty()) {
            return Response.error("Unknown command: " + request.command());
        }
        Optional<Command> command = provider.find(name.get());
        if (command.isEmpty()) {
            return Response.error("Command is not supported: " + name.get());
        }
        try {
            return command.get().execute(request.parameters());
        } catch (InvalidParameterException | ValidationException e) {
            return Response.error("Invalid input: " + e.getMessage());
        } catch (EntityNotFoundException e) {
            return Response.error("Not found: " + e.getMessage());
        } catch (BusinessRuleException e) {
            return Response.error("Operation rejected: " + e.getMessage());
        } catch (ServiceException e) {
            LOGGER.log(Level.SEVERE, "Command " + name.get() + " failed", e);
            return Response.error("Internal error: " + e.getMessage());
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Unexpected error in command " + name.get(), e);
            return Response.error("Unexpected error, see log for details");
        }
    }
}
