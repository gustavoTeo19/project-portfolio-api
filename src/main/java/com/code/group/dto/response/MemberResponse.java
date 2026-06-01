package com.code.group.dto.response;

import com.code.group.entity.Member;
import lombok.Data;

@Data
public class MemberResponse {
    private Long id;
    private String name;
    private String role;

    public static MemberResponse from(Member member) {
        MemberResponse response = new MemberResponse();
        response.setId(member.getId());
        response.setName(member.getName());
        response.setRole(member.getRole());
        return response;
    }
}