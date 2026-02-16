package com.blog.authapp.Services;

import com.blog.authapp.Dtos.UserDto;

public interface AuthService {
    UserDto register(UserDto userDto);
}
