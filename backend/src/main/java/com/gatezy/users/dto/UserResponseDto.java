package com.gatezy.users.dto;

import com.gatezy.users.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private UUID id;
    private String name;
    private String email;
    private String phone;
    private Role role;
    private String collegeId;
    private Boolean isVerified;
    private Boolean isActive;
    private UUID universityId;
    private Instant createdAt;

    // NOTE: passwordHash, deletedAt, and other internal fields are NEVER exposed
}
