package com.blog.authapp.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name = "user_roles")
public class Roles {
    @Id
    private UUID id=UUID.randomUUID();
    @Column( unique = true)
    private String name;

}
