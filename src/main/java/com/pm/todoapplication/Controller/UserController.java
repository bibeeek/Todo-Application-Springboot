package com.pm.todoapplication.Controller;

import com.pm.todoapplication.DTOs.LoginRequestDto;
import com.pm.todoapplication.DTOs.SignupRequestDto;
import com.pm.todoapplication.Entity.Users;
import com.pm.todoapplication.Exceptions.ApiResponse;
import com.pm.todoapplication.Services.UserServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/users")
@Tag(name = "User",description = "API for users")
public class UserController {



    private final UserServices userServices;


    public UserController(UserServices userServices) {
        this.userServices = userServices;
    }


    //Lists all users and their todo
    @GetMapping("/allusers")
    @Operation(summary = "List All Users")
    public ResponseEntity<ApiResponse<List<Users>>> getAllUsers(){
        List<Users> all = userServices.findAll();
        ApiResponse<List<Users>> response=new ApiResponse<>(HttpStatus.OK.value(), "Users Fetched Successfully", LocalDateTime.now(),all);
        return new ResponseEntity<>(response,HttpStatus.OK);

    }

    //Delete User and all their todos
    @DeleteMapping("/deleteuser/{username}")
    @Operation(summary = "Delete User")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String username){
        userServices.deleteUser(username);
        ApiResponse<Void> response=new ApiResponse<>(HttpStatus.NO_CONTENT.value(),"User Deleted Successfully",LocalDateTime.now(),null );
        return new ResponseEntity<>(response,HttpStatus.NO_CONTENT);
    }


    //Create A New User
    @PostMapping("/createuser")
    @Operation(summary = "Create A New User")
    public ResponseEntity<ApiResponse<Void>> createUser(@RequestBody SignupRequestDto user){
        userServices.createNewUser(user);
        ApiResponse<Void> response=new ApiResponse<>(HttpStatus.CREATED.value(),"User Created Successfully",LocalDateTime.now(),null );
        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }

    //Login User
    @PostMapping("/login")
    @Operation(summary = "Login User")
    public ResponseEntity<ApiResponse<Void>> loginUser(@RequestBody LoginRequestDto dto){

        userServices.loginUser(dto);
        ApiResponse<Void> response=new ApiResponse<>(HttpStatus.OK.value(),"User Logged In Successfully",LocalDateTime.now(),null );
        return new ResponseEntity<>(response,HttpStatus.OK);
    }


}
