package com.library.view;

import com.library.controller.command.CommandName;

import java.util.List;

/**
 * One selectable menu entry bound to a controller command.
 */
public record MenuItem(String label, CommandName command, List<InputField> fields) {

    public MenuItem {
        fields = List.copyOf(fields);
    }

    public MenuItem(String label, CommandName command, InputField... fields) {
        this(label, command, List.of(fields));
    }
}
