package com.example.AppImpl.service;

import com.example.AppImpl.dto.UserDto;

public interface UserService {
    UserDto createUser(UserDto userDto);
    UserDto getUserById(Long id);

    UserDto getUserByEmail(String email);
}
