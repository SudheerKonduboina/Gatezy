package com.gatezy.users;

import com.gatezy.users.dto.UserResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "universityId", source = "universityId")
    UserResponseDto toDto(UserEntity entity);
}
