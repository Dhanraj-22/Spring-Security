package com.blog.authapp.Security;

import com.blog.authapp.Entity.User;
import com.blog.authapp.Exception.ResourceNotFoundException;
import com.blog.authapp.repositories.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepo userRepo;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
     User user   = userRepo.findByEmail(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return user;
    }
}
