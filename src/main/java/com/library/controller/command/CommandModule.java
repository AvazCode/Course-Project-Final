package com.library.controller.command;

/**
 * A group of related commands (books, members, loans...) that registers itself in the provider.
 */
public interface CommandModule {

    void registerCommands(CommandProvider provider);
}
