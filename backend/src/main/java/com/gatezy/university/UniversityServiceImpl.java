package com.gatezy.university;

import com.gatezy.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UniversityServiceImpl implements UniversityService {

    private static final String DEFAULT_UNIVERSITY_CODE = "DEFAULT";

    private final UniversityRepository universityRepository;

    @Override
    public UniversityEntity getUniversityById(UUID id) {
        return universityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("University", "id", id));
    }

    @Override
    public UniversityEntity getUniversityByCode(String code) {
        return universityRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("University", "code", code));
    }

    @Override
    public List<UniversityEntity> getActiveUniversities() {
        return universityRepository.findByIsActiveTrue();
    }

    @Override
    public UniversityEntity getDefaultUniversity() {
        return universityRepository.findByCode(DEFAULT_UNIVERSITY_CODE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Default university not found. Ensure seed migration has run."));
    }
}
