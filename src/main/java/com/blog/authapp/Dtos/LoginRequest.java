package com.blog.authapp.Dtos;

public record LoginRequest(String email, String password) {
    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;

    }
}
