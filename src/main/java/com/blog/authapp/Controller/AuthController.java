package com.blog.authapp.Controller;

import com.blog.authapp.Dtos.LoginRequest;
import com.blog.authapp.Dtos.TokenResponse;
import com.blog.authapp.Dtos.UserDto;
import com.blog.authapp.Entity.User;
import com.blog.authapp.Exception.ResourceNotFoundException;
import com.blog.authapp.Security.JwtService;
import com.blog.authapp.Services.AuthService;
import com.blog.authapp.repositories.UserRepo;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/registration/")
@AllArgsConstructor
public class AuthController {
    private AuthService authService;

    private  AuthenticationManager authenticationManager;

    private final UserRepo userRepo;


    private final JwtService jwtService;


    private final ModelMapper  ModelMapper;


    @PostMapping("/login")
    public ResponseEntity<TokenResponse>  login(@ RequestBody LoginRequest loginRequest){

         Authentication authentication =authenticated(loginRequest);
         User user=userRepo.findByEmail(loginRequest.email()).orElseThrow(()->new ResourceNotFoundException("User not found"));
      if(!user.isEnabled()){
         throw  new DisabledException("User is disable");
      }
      String accessToken = jwtService.generateAccessToken(user);
    TokenResponse tokenResponse=  TokenResponse.of(accessToken,"",jwtService.getAccessTokenValiditySeconds(),ModelMapper.map(user,UserDto.class));
      return ResponseEntity.ok(tokenResponse);
    }
    private Authentication authenticated(LoginRequest loginRequest)
    {
        try{
               authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.email(),loginRequest.password()));
        }
        catch(Exception e){
           throw new ResourceNotFoundException("username or password wrong ");
        }
return null;
    }


    @PostMapping("/newRegistration")
    public ResponseEntity<UserDto> registration(@RequestBody UserDto userDto) {
        return ResponseEntity.status(HttpStatus.OK).body(authService.register(userDto));
    }
}
