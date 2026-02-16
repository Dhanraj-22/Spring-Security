package com.blog.authapp.Services;

import com.blog.authapp.Dtos.UserDto;
import com.blog.authapp.Entity.Provider;
import com.blog.authapp.Entity.User;
import com.blog.authapp.Exception.ResourceNotFoundException;
import com.blog.authapp.Helper.UserHelper;
import com.blog.authapp.repositories.UserRepo;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{


    @Autowired
    public ModelMapper modelMapper ;

    @Autowired
    private UserRepo userRepo;
    @Override
    public UserDto createUser(UserDto userDto) {
        if(userDto.getEmail()==null || userDto.getEmail().isBlank())
        {
            throw new IllegalArgumentException("email is required");
        }

        if(userRepo.existsByEmail(userDto.getEmail()))
        {
            throw new IllegalArgumentException("email already exists");
        }
     User user=   modelMapper.map(userDto, User.class);
        user.setProvider(userDto.getProvider()!=null ? userDto.getProvider() : Provider.LOCAL);
     User saveduser= userRepo.save(user);

        return new ModelMapper().map(saveduser,UserDto.class);
    }

    @Override
    public UserDto getUserByEmail(String email) {
        User user =userRepo.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("user not found by these email"));
        return new ModelMapper().map(user,UserDto.class);

    }

    @Override
    public UserDto updateUser(UserDto userDto, String userId) {
        UUID uId =UserHelper.parseUUID(userId);
        User existuser =userRepo.findById(uId).orElseThrow(()->new ResourceNotFoundException("user cannot be update because user not found by these id"));
        existuser.setEmail(userDto.getEmail());
        existuser.setName(userDto.getName());
        existuser.setPassword(userDto.getPassword());
        User saveduser= userRepo.save(existuser);
        return modelMapper.map(saveduser,UserDto.class);
    }

    @Override
    public void deleteUser(String userId) {
      UUID uId= UserHelper.parseUUID(userId);
     User user= userRepo.findById(uId).orElseThrow(()->new ResourceNotFoundException("user not found of this id"));
       userRepo.delete(user);
    }

    @Override
    public UserDto getUserById(String userId) {
        UUID uId=UserHelper.parseUUID(userId);
        User user =userRepo.findById(uId).orElseThrow(()->new ResourceNotFoundException("user not found of this id"));
        return modelMapper.map(user,UserDto.class);
    }

    @Override
    public Iterable<UserDto> getAllUsers() {
        return userRepo.findAll().
                stream().
                map(user ->
                        modelMapper.map(user,UserDto.class)).
                toList();
    }
}
