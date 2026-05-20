package com.gatezy.users;

import com.gatezy.common.exception.ResourceNotFoundException;
import com.gatezy.users.dto.UserResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponseDto getUserById(UUID id) {
        UserEntity user = getUserEntityById(id);
        return userMapper.toDto(user);
    }

    @Override
    public UserResponseDto getUserByEmail(String email) {
        UserEntity user = getUserEntityByEmail(email);
        return userMapper.toDto(user);
    }

    @Override
    public UserEntity getUserEntityByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @Override
    public UserEntity getUserEntityById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }
}
