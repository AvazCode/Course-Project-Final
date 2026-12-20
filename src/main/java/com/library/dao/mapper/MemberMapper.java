package com.library.dao.mapper;

import com.library.entity.Member;

import java.time.LocalDate;
import java.util.List;

public class MemberMapper implements EntityMapper<Member> {

    private static final int FIELD_COUNT = 6;

    @Override
    public List<String> toFields(Member member) {
        return List.of(
                String.valueOf(member.getId()),
                member.getFullName(),
                member.getEmail(),
                member.getPhone(),
                member.getRegistrationDate().toString(),
                String.valueOf(member.isActive()));
    }

    @Override
    public Member fromFields(List<String> fields) {
        MapperSupport.requireFieldCount(fields, FIELD_COUNT, "member");
        return new Member(
                Long.parseLong(fields.get(0)),
                fields.get(1),
                fields.get(2),
                fields.get(3),
                LocalDate.parse(fields.get(4)),
                Boolean.parseBoolean(fields.get(5)));
    }
}
