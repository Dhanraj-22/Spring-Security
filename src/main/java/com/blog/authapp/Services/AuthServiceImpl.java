package com.blog.authapp.Services;

import com.blog.authapp.Dtos.UserDto;
import com.blog.authapp.repositories.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {
    private  UserService userService;
    private final PasswordEncoder passwordEncoder;
    @Override
    public UserDto register(UserDto userDto) {
     userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));

      UserDto userDto1=   userService.createUser(userDto);
        return userDto1;
    }
}
