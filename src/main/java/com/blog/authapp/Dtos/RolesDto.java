package com.blog.authapp.Dtos;

import jakarta.persistence.Column;
import lombok.*;

import java.util.UUID;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RolesDto {
    private UUID id;

    private String name;

}
