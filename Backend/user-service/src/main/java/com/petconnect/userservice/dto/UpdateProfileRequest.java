package com.petconnect.userservice.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/** Fields a user may update on their own profile. */
@Data
public class UpdateProfileRequest {

    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @Size(max = 30)
    private String phone;

    @Size(max = 255)
    private String address;
}
