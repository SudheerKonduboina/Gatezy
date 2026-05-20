package com.gatezy.auth.dto;

import com.gatezy.common.constants.ValidationConstants;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDto {

    @NotBlank(message = "Name is required")
    @Size(min = ValidationConstants.NAME_MIN, max = ValidationConstants.NAME_MAX,
          message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = ValidationConstants.PHONE_PATTERN, message = ValidationConstants.PHONE_MESSAGE)
    private String phone;

    @NotBlank(message = "Password is required")
    @Pattern(regexp = ValidationConstants.PASSWORD_PATTERN, message = ValidationConstants.PASSWORD_MESSAGE)
    private String password;

    @NotBlank(message = "College ID is required")
    @Pattern(regexp = ValidationConstants.COLLEGE_ID_PATTERN, message = ValidationConstants.COLLEGE_ID_MESSAGE)
    private String collegeId;

    private UUID universityId;
}
