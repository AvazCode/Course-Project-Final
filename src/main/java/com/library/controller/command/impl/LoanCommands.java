package com.library.controller.command.impl;

import com.library.controller.Response;
import com.library.controller.command.CommandModule;
import com.library.controller.command.CommandName;
import com.library.controller.command.CommandProvider;
import com.library.controller.command.Parameters;
import com.library.entity.Book;
import com.library.entity.Loan;
import com.library.entity.Member;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.service.exception.EntityNotFoundException;
import com.library.service.exception.ServiceException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Commands for lending and returning books.
 */
public class LoanCommands implements CommandModule {

    private static final List<String> HEADERS =
            List.of("Loan", "Book", "Member", "Issued", "Due", "Returned", "Status", "Fine");
    private static final String UNKNOWN = "<deleted>";

    private final LoanService loanService;
    private final BookService bookService;
    private final MemberService memberService;
    private final Clock clock;

    public LoanCommands(LoanService loanService, BookService bookService,
                        MemberService memberService, Clock clock) {
        this.loanService = loanService;
        this.bookService = bookService;
        this.memberService = memberService;
        this.clock = clock;
    }

    @Override
    public void registerCommands(CommandProvider provider) {
        provider.register(CommandName.ISSUE_BOOK, p -> {
                    Loan loan = loanService.issueBook(Parameters.getLong(p, Parameters.BOOK_ID),
                            Parameters.getLong(p, Parameters.MEMBER_ID));
                    return Response.success("Loan " + loan.getId() + " created: '" + bookTitle(loan)
                            + "' issued to " + memberName(loan) + ", due " + loan.getDueDate());
                })
                .register(CommandName.RETURN_BOOK, p -> {
                    LoanService.ReturnResult result = loanService.returnBook(Parameters.getLong(p, Parameters.LOAN_ID));
                    String fineInfo = result.overdueDays() > 0
                            ? " Returned " + result.overdueDays() + " day(s) late, fine to pay: " + result.fine()
                            : " Returned on time, no fine.";
                    return Response.success("'" + bookTitle(result.loan()) + "' returned." + fineInfo);
                })
                .register(CommandName.EXTEND_LOAN, p -> {
                    Loan loan = loanService.extendLoan(Parameters.getLong(p, Parameters.LOAN_ID));
                    return Response.success("Loan " + loan.getId() + " extended until " + loan.getDueDate());
                })
                .register(CommandName.LIST_ACTIVE_LOANS, p -> toTable("Active loans", loanService.findActiveLoans()))
                .register(CommandName.LIST_OVERDUE_LOANS, p -> toTable("Overdue loans", loanService.findOverdueLoans()))
                .register(CommandName.MEMBER_LOANS, p -> {
                    long memberId = Parameters.getLong(p, Parameters.MEMBER_ID);
                    Member member = memberService.findById(memberId);
                    return toTable("Loan history of " + member.getFullName(), loanService.findLoansByMember(memberId));
                });
    }

    private Response toTable(String title, List<Loan> loans) throws ServiceException {
        LocalDate today = LocalDate.now(clock);
        List<List<String>> rows = new ArrayList<>();
        for (Loan loan : loans) {
            BigDecimal fine = loanService.calculateFine(loan);
            rows.add(List.of(
                    String.valueOf(loan.getId()),
                    loan.getBookId() + " " + bookTitle(loan),
                    loan.getMemberId() + " " + memberName(loan),
                    loan.getIssueDate().toString(),
                    loan.getDueDate().toString(),
                    loan.isReturned() ? loan.getReturnDate().toString() : "-",
                    loan.getStatus(today).name(),
                    fine.signum() == 0 ? "-" : fine.toPlainString()));
        }
        return Response.table(title + " (" + rows.size() + ")", HEADERS, rows);
    }

    private String bookTitle(Loan loan) throws ServiceException {
        try {
            Book book = bookService.findById(loan.getBookId());
            return book.getTitle();
        } catch (EntityNotFoundException e) {
            return UNKNOWN;
        }
    }

    private String memberName(Loan loan) throws ServiceException {
        try {
            Member member = memberService.findById(loan.getMemberId());
            return member.getFullName();
        } catch (EntityNotFoundException e) {
            return UNKNOWN;
        }
    }
}
