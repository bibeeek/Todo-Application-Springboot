package com.pm.todoapplication.Services;

import com.pm.todoapplication.DTOs.LoginRequestDto;
import com.pm.todoapplication.DTOs.SignupRequestDto;
import com.pm.todoapplication.Entity.Users;
import com.pm.todoapplication.Exceptions.BadRequestException;
import com.pm.todoapplication.Exceptions.ResourceNotFoundException;
import com.pm.todoapplication.Helper.ValidationHelper;
import com.pm.todoapplication.Repository.TodoRepository;
import com.pm.todoapplication.Repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserServices {

    private final UserRepository userRepository;
    private final ValidationHelper validationHelper=new ValidationHelper();
    private final TodoRepository todoRepository;

    public UserServices(UserRepository userRepository, TodoRepository todoRepository) {
        this.userRepository = userRepository;
        this.todoRepository = todoRepository;
    }

    //Create A New User-Signup
    public void createNewUser(SignupRequestDto dto){

        validationHelper.validateUser(dto);

        if (userRepository.existsByUsername(dto.getUsername())){
            throw new BadRequestException("Username is already in use");
        }
        Users users = new Users();

        users.setUsername(dto.getUsername());
        users.setPassword(dto.getPassword());
        users.setTodos(new ArrayList<>());
        userRepository.save(users);
    }

    //Find All Users
    public List<Users> findAll(){
        return userRepository.findAll();
    }


    //Remove User and all their todos
    public void deleteUser(String username){

        Users foundUser = userRepository.findByUsername(username);
        if (foundUser == null) {
            throw new ResourceNotFoundException("User not found");
        }

        todoRepository.deleteAll(foundUser.getTodos());
        userRepository.deleteByUsername(username);
    }

    //Login User
    public void loginUser(LoginRequestDto loginRequestDto){

        Users foundUser = userRepository.findByUsername(loginRequestDto.getUsername());
        if (foundUser == null) {
            throw new ResourceNotFoundException("User not found");
        }
        System.out.println("password"+ loginRequestDto.getPassword());
        if(!(foundUser.getPassword().equals(loginRequestDto.getPassword()))){
            throw new BadRequestException("Password is incorrect");
        }
    }



}
