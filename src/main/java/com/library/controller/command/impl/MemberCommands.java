package com.library.controller.command.impl;

import com.library.controller.Response;
import com.library.controller.command.CommandModule;
import com.library.controller.command.CommandName;
import com.library.controller.command.CommandProvider;
import com.library.controller.command.Parameters;
import com.library.entity.Member;
import com.library.service.MemberService;

import java.util.List;

/**
 * Commands for managing library members.
 */
public class MemberCommands implements CommandModule {

    private static final List<String> HEADERS =
            List.of("ID", "Full name", "Email", "Phone", "Registered", "Status");

    private final MemberService memberService;

    public MemberCommands(MemberService memberService) {
        this.memberService = memberService;
    }

    @Override
    public void registerCommands(CommandProvider provider) {
        provider.register(CommandName.LIST_MEMBERS, p -> toTable("All members", memberService.findAll()))
                .register(CommandName.SEARCH_MEMBERS, p -> toTable("Search results",
                        memberService.searchByName(Parameters.getString(p, Parameters.NAME))))
                .register(CommandName.REGISTER_MEMBER, p -> {
                    Member member = memberService.register(
                            Parameters.getString(p, Parameters.NAME),
                            Parameters.getString(p, Parameters.EMAIL),
                            Parameters.getString(p, Parameters.PHONE));
                    return Response.success("Member registered with id " + member.getId() + ": " + member.getFullName());
                })
                .register(CommandName.UPDATE_MEMBER, p -> {
                    Member member = memberService.updateContacts(
                            Parameters.getLong(p, Parameters.ID),
                            Parameters.getString(p, Parameters.EMAIL),
                            Parameters.getString(p, Parameters.PHONE));
                    return Response.success("Contacts of " + member.getFullName() + " updated");
                })
                .register(CommandName.DEACTIVATE_MEMBER, p -> {
                    Member member = memberService.deactivate(Parameters.getLong(p, Parameters.ID));
                    return Response.success("Member " + member.getFullName() + " deactivated");
                });
    }

    private static Response toTable(String title, List<Member> members) {
        List<List<String>> rows = members.stream()
                .map(member -> List.of(
                        String.valueOf(member.getId()),
                        member.getFullName(),
                        member.getEmail(),
                        member.getPhone(),
                        member.getRegistrationDate().toString(),
                        member.isActive() ? "active" : "inactive"))
                .toList();
        return Response.table(title + " (" + rows.size() + ")", HEADERS, rows);
    }
}
