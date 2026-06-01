package com.code.group.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AssociateMembersRequest {

    @NotEmpty(message = "Lista de membros não pode ser vazia")
    private List<Long> memberIds;
}