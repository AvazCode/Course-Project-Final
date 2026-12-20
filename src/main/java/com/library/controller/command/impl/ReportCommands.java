package com.library.controller.command.impl;

import com.library.controller.Response;
import com.library.controller.command.CommandModule;
import com.library.controller.command.CommandName;
import com.library.controller.command.CommandProvider;
import com.library.controller.command.Parameters;
import com.library.service.ReportService;

import java.util.List;

/**
 * Commands producing library reports.
 */
public class ReportCommands implements CommandModule {

    private final ReportService reportService;

    public ReportCommands(ReportService reportService) {
        this.reportService = reportService;
    }

    @Override
    public void registerCommands(CommandProvider provider) {
        provider.register(CommandName.STATISTICS, p -> {
                    ReportService.LibraryStatistics stats = reportService.getStatistics();
                    List<List<String>> rows = List.of(
                            List.of("Book titles", String.valueOf(stats.titles())),
                            List.of("Copies total", String.valueOf(stats.totalCopies())),
                            List.of("Copies on shelf", String.valueOf(stats.availableCopies())),
                            List.of("Members", String.valueOf(stats.members())),
                            List.of("Active loans", String.valueOf(stats.activeLoans())),
                            List.of("Overdue loans", String.valueOf(stats.overdueLoans())),
                            List.of("Outstanding fines", stats.outstandingFines().toPlainString()));
                    return Response.table("Library statistics", List.of("Metric", "Value"), rows);
                })
                .register(CommandName.POPULAR_BOOKS, p -> {
                    List<ReportService.PopularBook> books =
                            reportService.getMostPopularBooks(Parameters.getInt(p, Parameters.LIMIT));
                    List<List<String>> rows = books.stream()
                            .map(book -> List.of(book.title(), book.author(), String.valueOf(book.timesBorrowed())))
                            .toList();
                    return Response.table("Most popular books", List.of("Title", "Author", "Times borrowed"), rows);
                });
    }
}
