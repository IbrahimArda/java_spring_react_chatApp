package com.ibardo77.chatApp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserDto1 {


    private Long id;

    @NotBlank(message = "username is required")
    @Size(min = 3, message = "username must be at least 3 characters long")
    private String username;

    //^ -> metnin başı
    //(?=.*[A-Z] -> en az bir büyük harf içersin
    //.{4,} -> en az 4 karakterden oluşsun.
    //$ -> metnin sonu
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9]).{4,}$", message = "password must contain at least one uppercase letter and one number")
    @NotBlank(message = "password is required")
    @Size(min = 4, message = "password must be at least 4 characters long")
    private String password;

    @Email
    @NotBlank(message = "email is required")
    private String email;

    private boolean online;

    public UserDto1(Long id, String username, String password, String email, boolean online) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.online = online;
    }

    public UserDto1 () {}


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }
}
