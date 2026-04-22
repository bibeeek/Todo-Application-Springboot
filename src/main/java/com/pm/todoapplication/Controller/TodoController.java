package com.pm.todoapplication.Controller;


import com.pm.todoapplication.DTOs.TodoRequestDto;
import com.pm.todoapplication.DTOs.TodoResponseDto;
import com.pm.todoapplication.Entity.Todo;
import com.pm.todoapplication.Enum.Status;
import com.pm.todoapplication.Exceptions.ApiResponse;
import com.pm.todoapplication.Services.TodoServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/admin")
@Tag(name = "Todo",description = "API for todos")
public class TodoController {

    private final TodoServices todoServices;

    public TodoController( TodoServices todoServices) {
        this.todoServices = todoServices;

    }


    //Lists all todos
    @GetMapping("/findall")
    @Operation(summary = "Lists all todos")
    public ResponseEntity<ApiResponse<List<TodoResponseDto>>> findAll(
            @RequestParam  int page,
            @RequestParam int size
    ){
        List<TodoResponseDto> todos = todoServices.getTodos(page,size);
        ApiResponse<List<TodoResponseDto>> response=new ApiResponse<>(HttpStatus.OK.value(), "Todos Fetched Successfully,",
                LocalDateTime.now(),todos);
        return new ResponseEntity<>(response,HttpStatus.OK);
    }


    @GetMapping("/findall/{username}")
    @Operation(summary = "Lists all todos of a user")
    public ResponseEntity<ApiResponse<List<TodoResponseDto>>> findAllByUsername(@PathVariable String username){
        List<TodoResponseDto> todosByUsername = todoServices.getTodosByUsername(username);
        ApiResponse<List<TodoResponseDto>> response=new ApiResponse<>(HttpStatus.OK.value(), "Todos Fetched Successfully Of User,",
                LocalDateTime.now(),todosByUsername);
        return new ResponseEntity<>(response,HttpStatus.OK);
    }


    //create a todo
    @PostMapping("/save/{username}")
    @Operation(summary = "Create a new Todo")
    public ResponseEntity<ApiResponse<Void>> saveTodo(@RequestBody TodoRequestDto dto, @PathVariable String username){
        todoServices.createTodo(dto,username);
        ApiResponse<Void> response=new ApiResponse<>(HttpStatus.CREATED.value(),"Todo Created Successfully",LocalDateTime.now(),null );
        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }

    //delete todo by id
    @DeleteMapping("/deletebyid/{username}/{id}")
    @Operation(summary = "Delete todo by id")
    public ResponseEntity<ApiResponse<Void>>  deleteTodo(@PathVariable String username,@PathVariable String id){

        todoServices.deleteTodos(username,id);
        ApiResponse<Void> response=new ApiResponse<>(HttpStatus.NO_CONTENT.value(),"Todo Deleted Successfully",LocalDateTime.now(),null );
        return new ResponseEntity<>(response,HttpStatus.NO_CONTENT);
    }

    //delete todo by title
    @DeleteMapping("/deletebytitle/{username}/{title}")
    @Operation(summary = "Delete Todo By title")
    public ResponseEntity<ApiResponse<Void>> deleteTodoByTitle(@PathVariable String username,@PathVariable String title){

        todoServices.deleteTodosByName(username,title);
        ApiResponse<Void> response=new ApiResponse<>(HttpStatus.NO_CONTENT.value(),"Todo Deleted Successfully",LocalDateTime.now(),null );
        return new ResponseEntity<>(response,HttpStatus.NO_CONTENT);
    }

    //update todo by id
    @PutMapping("/updatetodo/{username}/{id}")
    public ResponseEntity<ApiResponse<Void>> updateTodo(
            @PathVariable("username") String username,
            @PathVariable("id") String id,
            @RequestBody Todo todo) {
        todoServices.updateTodo(id, todo, username);
        ApiResponse<Void> response = new ApiResponse<>(HttpStatus.OK.value(), "Todo Updated Successfully", LocalDateTime.now(), null);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //delete all todos
    @DeleteMapping("/all/{username}")
    @Operation(summary = "Delete All Todos")
    public ResponseEntity<ApiResponse<Void>> deleteAll(@PathVariable String username){
        todoServices.deleteAll(username);
        ApiResponse<Void> response=new ApiResponse<>(HttpStatus.NO_CONTENT.value(),"All Todo Deleted Successfully",LocalDateTime.now(),null );
        return new ResponseEntity<>(response,HttpStatus.NO_CONTENT);

    }


    @GetMapping("/findby/{username}")
    @Operation(summary = "Find Todos based on user preference")
    public ResponseEntity<ApiResponse<List<TodoResponseDto>>> findBasedOnUserPreference(
            @PathVariable String username,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false,defaultValue = "asc") String order,
            @RequestParam(required = false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate startdate,
            @RequestParam(required = false)@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate enddate,
            @RequestParam(required=false) Status status
            ){
        List<TodoResponseDto> sortedTodos = todoServices.getSortedTodos(username, sortBy, order, startdate, enddate, status);
        ApiResponse<List<TodoResponseDto>> response=new ApiResponse<>(HttpStatus.OK.value(),"Todos Fetched Successfully",LocalDateTime.now(),sortedTodos);
        return new ResponseEntity<>(response,HttpStatus.OK);
    }

}
