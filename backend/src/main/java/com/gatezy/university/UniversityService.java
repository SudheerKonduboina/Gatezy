package com.gatezy.university;

import java.util.List;
import java.util.UUID;

public interface UniversityService {

    UniversityEntity getUniversityById(UUID id);

    UniversityEntity getUniversityByCode(String code);

    List<UniversityEntity> getActiveUniversities();

    UniversityEntity getDefaultUniversity();
}
