package com.gatezy.users;

import com.gatezy.users.dto.UserResponseDto;

import java.util.UUID;

public interface UserService {

    UserResponseDto getUserById(UUID id);

    UserResponseDto getUserByEmail(String email);

    UserEntity getUserEntityByEmail(String email);

    UserEntity getUserEntityById(UUID id);
}
