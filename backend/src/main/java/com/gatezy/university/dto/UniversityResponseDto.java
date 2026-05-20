package com.gatezy.university.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UniversityResponseDto {

    private UUID id;
    private String name;
    private String code;
    private String domain;
    private String city;
    private String state;
    private Boolean isActive;
}
