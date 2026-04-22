package com.pm.todoapplication.Helper;

import com.pm.todoapplication.DTOs.SignupRequestDto;
import com.pm.todoapplication.Entity.Users;

public class ValidationHelper {



    public void validateUser(SignupRequestDto users){
if(users.getUsername()==null||users.getUsername().isBlank()||users.getUsername().isEmpty()||users.getPassword()==null||users.getPassword().isBlank()||users.getPassword().isEmpty()){
    throw new RuntimeException("Username or Password is empty");
}
    }

}
