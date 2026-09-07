package com.capital.captialsbank.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class UserUpdateRequest {
    @NotBlank
    private String mobileNumber; // identifier

    private String firstName;
    private String lastName;
    private String email;
    private String dateOfBirth;
}
