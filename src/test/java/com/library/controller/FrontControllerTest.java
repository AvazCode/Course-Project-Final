package com.library.controller;

import com.library.controller.command.CommandName;
import com.library.controller.command.CommandProvider;
import com.library.controller.command.InvalidParameterException;
import com.library.controller.command.Parameters;
import com.library.service.exception.BusinessRuleException;
import com.library.service.exception.EntityNotFoundException;
import com.library.service.exception.ServiceException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FrontControllerTest {

    private static Controller controllerWith(CommandName name, com.library.controller.command.Command command) {
        return new FrontController(new CommandProvider().register(name, command));
    }

    @Test
    void unknownCommandProducesError() {
        Response response = new FrontController(new CommandProvider()).handle(Request.of("FLY_TO_MOON"));
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Unknown command"));
    }

    @Test
    void unregisteredCommandProducesError() {
        Response response = new FrontController(new CommandProvider()).handle(Request.of("list_books"));
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("not supported"));
    }

    @Test
    void commandResultIsReturned() {
        Controller controller = controllerWith(CommandName.LIST_BOOKS,
                p -> Response.table("Books", List.of("ID"), List.of(List.of("1"))));
        Response response = controller.handle(Request.of("LIST_BOOKS"));
        assertTrue(response.isSuccess());
        assertTrue(response.hasTable());
        assertEquals("1", response.getRows().get(0).get(0));
    }

    @Test
    void parametersArePassedToCommand() {
        Controller controller = controllerWith(CommandName.REMOVE_BOOK,
                p -> Response.success("removed " + Parameters.getLong(p, Parameters.ID)));
        Response response = controller.handle(new Request("REMOVE_BOOK", Map.of(Parameters.ID, " 7 ")));
        assertEquals("removed 7", response.getMessage());
    }

    @Test
    void exceptionsAreTranslatedToErrorMessages() {
        assertError(p -> {
            throw new InvalidParameterException("bad id");
        }, "Invalid input: bad id");
        assertError(p -> {
            throw new EntityNotFoundException("Book", 5);
        }, "Not found: Book with id 5 was not found");
        assertError(p -> {
            throw new BusinessRuleException("no copies");
        }, "Operation rejected: no copies");
        assertError(p -> {
            throw new ServiceException("disk full");
        }, "Internal error: disk full");
        assertError(p -> {
            throw new IllegalStateException("boom");
        }, "Unexpected error, see log for details");
    }

    private static void assertError(com.library.controller.command.Command command, String expectedMessage) {
        Response response = controllerWith(CommandName.STATISTICS, command).handle(Request.of("STATISTICS"));
        assertFalse(response.isSuccess());
        assertEquals(expectedMessage, response.getMessage());
    }
}
