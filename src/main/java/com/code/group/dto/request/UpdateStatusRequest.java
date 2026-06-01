package com.code.group.dto.request;

import com.code.group.enums.ProjectStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {

    @NotNull(message = "Status é obrigatório")
    private ProjectStatus status;
}