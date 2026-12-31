package com.ecommerce.user.services;

import com.ecommerce.user.dtos.UserRequestDto;
import com.ecommerce.user.dtos.UserResponseDto;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<UserResponseDto> fetchAllUsers();

    String addUser(UserRequestDto user);

    Optional<UserResponseDto> getUserById(String id);

    Optional<UserResponseDto> updateUserById(String id, UserRequestDto user);
}
