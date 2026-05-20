package com.gatezy.university;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UniversityRepository extends JpaRepository<UniversityEntity, UUID> {

    Optional<UniversityEntity> findByCode(String code);

    Optional<UniversityEntity> findByDomain(String domain);

    List<UniversityEntity> findByIsActiveTrue();
}
