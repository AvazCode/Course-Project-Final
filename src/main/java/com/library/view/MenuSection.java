package com.library.view;

import java.util.List;

/**
 * A group of menu items shown as a sub-menu.
 */
public record MenuSection(String title, List<MenuItem> items) {

    public MenuSection {
        items = List.copyOf(items);
    }
}
