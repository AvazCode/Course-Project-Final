package com.library.service.impl;

import com.library.dao.DaoException;
import com.library.service.exception.ServiceException;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Translates data access failures into service exceptions in a single place.
 */
abstract class AbstractService {

    private static final Logger LOGGER = Logger.getLogger(AbstractService.class.getName());

    @FunctionalInterface
    protected interface DaoAction<R> {
        R execute() throws DaoException;
    }

    protected <R> R withDao(DaoAction<R> action) throws ServiceException {
        try {
            return action.execute();
        } catch (DaoException e) {
            LOGGER.log(Level.SEVERE, "Data access failure", e);
            throw new ServiceException("Data storage error: " + e.getMessage(), e);
        }
    }
}
