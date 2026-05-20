package com.gatezy.university;

import com.gatezy.common.constants.ApiConstants;
import com.gatezy.common.response.ApiResponse;
import com.gatezy.university.dto.UniversityResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_V1 + "/universities")
@RequiredArgsConstructor
@Tag(name = "University", description = "University public directory endpoints")
public class UniversityController {

    private final UniversityService universityService;
    private final UniversityMapper universityMapper;

    @GetMapping
    @Operation(summary = "Get all active universities")
    public ResponseEntity<ApiResponse<List<UniversityResponseDto>>> getActiveUniversities() {
        List<UniversityResponseDto> list = universityService.getActiveUniversities().stream()
                .map(universityMapper::toDto)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(list, "Universities fetched successfully"));
    }
}
