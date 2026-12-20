package com.library.dao.mapper;

import java.util.List;

final class MapperSupport {

    private MapperSupport() {
    }

    static void requireFieldCount(List<String> fields, int expected, String entityName) {
        if (fields.size() != expected) {
            throw new IllegalArgumentException("Invalid " + entityName + " record: expected "
                    + expected + " fields but found " + fields.size());
        }
    }
}
