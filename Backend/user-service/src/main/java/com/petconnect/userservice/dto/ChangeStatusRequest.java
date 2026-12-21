package com.petconnect.userservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeStatusRequest {

    @NotNull(message = "Enabled flag is required")
    private Boolean enabled;
}
