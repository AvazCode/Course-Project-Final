package com.library.controller.command;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Registry that maps command names to command implementations.
 */
public class CommandProvider {

    private final Map<CommandName, Command> commands = new EnumMap<>(CommandName.class);

    public CommandProvider register(CommandName name, Command command) {
        if (commands.putIfAbsent(name, command) != null) {
            throw new IllegalStateException("Command already registered: " + name);
        }
        return this;
    }

    public CommandProvider registerAll(CommandModule module) {
        module.registerCommands(this);
        return this;
    }

    public Optional<Command> find(CommandName name) {
        return Optional.ofNullable(commands.get(name));
    }
}
