package com.pm.todoapplication.DTOs;

import com.pm.todoapplication.Entity.Todo;

import java.util.ArrayList;
import java.util.List;

public class SignupRequestDto {

    private String username;

    private String password;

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

}
