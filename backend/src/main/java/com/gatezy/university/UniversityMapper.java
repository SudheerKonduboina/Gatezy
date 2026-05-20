package com.gatezy.university;

import com.gatezy.university.dto.UniversityResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UniversityMapper {

    UniversityResponseDto toDto(UniversityEntity entity);
}
