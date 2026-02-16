package com.blog.authapp.Dtos;

import com.blog.authapp.Entity.Provider;
import com.blog.authapp.Entity.Roles;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class UserDto {



    private UUID id;
    private String email;
    private String name;
    private String password;
    private String image;
    private boolean enable=true;
    private Instant createdAt=Instant.now();
    private Instant updatedAt=Instant.now();


    private Provider provider=Provider.GOOGLE;

    private Set<RolesDto> roles=new HashSet<>();
}
