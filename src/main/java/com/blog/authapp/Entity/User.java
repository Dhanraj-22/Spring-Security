package com.blog.authapp.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class User implements UserDetails {



    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id" ,unique = true)
    private UUID id;
    @Column(name = "user_email", unique = true)
    private String email;
    private String name;
    private String password;
    private String image;
    private boolean enable=true;
    private Instant createdAt=Instant.now();
    private Instant updatedAt=Instant.now();


    private Provider provider=Provider.GOOGLE;
      @ManyToMany(fetch = FetchType.EAGER)
      @JoinTable(
              name = "user_role", joinColumns = @JoinColumn(
                      name = "user_id"
      ), inverseJoinColumns = @JoinColumn(name="role_id")
      )
            private Set<Roles> roles=new HashSet<>();
      @PrePersist
      protected void onCreate(){
       Instant now =Instant.now();
       if(createdAt==null){
           createdAt = now;
       }
   updatedAt = now;
      }
      @PreUpdate
      protected void onUpdate(){
          updatedAt = Instant.now();
      }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
       List<SimpleGrantedAuthority> authorities=   roles
                  .stream()
                  .map(role -> new SimpleGrantedAuthority(role.getName())).toList();
        return authorities;
    }
    @Override
    public String getUsername() {
        return this.email;
    }
    @Override
    public boolean isAccountNonExpired() {
          return true;
    }
    @Override
    public boolean isAccountNonLocked() {
          return true;
    }
    @Override
    public boolean isCredentialsNonExpired() {
          return true;
    }
    @Override
    public boolean isEnabled() {
          return enable;
    }

}
