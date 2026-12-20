package com.library.startup;

import com.library.controller.Controller;
import com.library.controller.FrontController;
import com.library.controller.command.CommandProvider;
import com.library.controller.command.impl.BookCommands;
import com.library.controller.command.impl.LoanCommands;
import com.library.controller.command.impl.MemberCommands;
import com.library.controller.command.impl.ReportCommands;
import com.library.dao.BookDao;
import com.library.dao.LoanDao;
import com.library.dao.MemberDao;
import com.library.dao.impl.FileBookDao;
import com.library.dao.impl.FileLoanDao;
import com.library.dao.impl.FileMemberDao;
import com.library.service.BookService;
import com.library.service.LoanPolicy;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.service.ReportService;
import com.library.service.impl.BookServiceImpl;
import com.library.service.impl.LoanServiceImpl;
import com.library.service.impl.MemberServiceImpl;
import com.library.service.impl.ReportServiceImpl;

import java.nio.file.Path;
import java.time.Clock;

/**
 * Composition root: the only place that knows concrete implementations and wires the layers together
 * (manual dependency injection, no frameworks).
 */
public final class ApplicationContext {

    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;
    private final Controller controller;

    public ApplicationContext(AppConfig config, Clock clock) {
        Path dataDir = config.getDataDirectory();
        BookDao bookDao = new FileBookDao(dataDir.resolve("books.csv"));
        MemberDao memberDao = new FileMemberDao(dataDir.resolve("members.csv"));
        LoanDao loanDao = new FileLoanDao(dataDir.resolve("loans.csv"));

        LoanPolicy policy = new LoanPolicy(config.getLoanPeriodDays(), config.getMaxActiveLoans(),
                config.getFinePerDay());
        bookService = new BookServiceImpl(bookDao, loanDao);
        memberService = new MemberServiceImpl(memberDao, loanDao, clock);
        loanService = new LoanServiceImpl(loanDao, bookDao, memberDao, policy, clock);
        ReportService reportService = new ReportServiceImpl(bookDao, memberDao, loanDao, loanService, clock);

        CommandProvider provider = new CommandProvider()
                .registerAll(new BookCommands(bookService))
                .registerAll(new MemberCommands(memberService))
                .registerAll(new LoanCommands(loanService, bookService, memberService, clock))
                .registerAll(new ReportCommands(reportService));
        controller = new FrontController(provider);
    }

    public Controller getController() {
        return controller;
    }

    public BookService getBookService() {
        return bookService;
    }

    public MemberService getMemberService() {
        return memberService;
    }

    public LoanService getLoanService() {
        return loanService;
    }
}
