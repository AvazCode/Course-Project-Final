package com.library.service;

import com.library.service.exception.ServiceException;

import java.math.BigDecimal;
import java.util.List;

public interface ReportService {

    LibraryStatistics getStatistics() throws ServiceException;

    /**
     * @param limit maximum number of entries
     * @return books ordered by the number of times they were borrowed
     */
    List<PopularBook> getMostPopularBooks(int limit) throws ServiceException;

    record LibraryStatistics(int titles, int totalCopies, int availableCopies, int members,
                             int activeLoans, int overdueLoans, BigDecimal outstandingFines) {
    }

    record PopularBook(String title, String author, long timesBorrowed) {
    }
}
