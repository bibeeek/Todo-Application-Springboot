package com.pm.todoapplication.Services;

import com.pm.todoapplication.DTOs.TodoRequestDto;
import com.pm.todoapplication.DTOs.TodoResponseDto;
import com.pm.todoapplication.Entity.Todo;
import com.pm.todoapplication.Entity.Users;
import com.pm.todoapplication.Enum.Status;
import com.pm.todoapplication.Exceptions.ResourceNotFoundException;
import com.pm.todoapplication.Helper.Converter;
import com.pm.todoapplication.Repository.TodoRepository;
import com.pm.todoapplication.Repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
public class TodoServices {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;
    Converter converter=new Converter();

    public TodoResponseDto convertToDto(Todo todo) {
        TodoResponseDto dto = new TodoResponseDto();

        dto.setTitle(todo.getTitle());
        dto.setDescription(todo.getDescription());
        dto.setStatus(Status.REMAINING.toString());
        dto.setCreatedAt(todo.getCreatedAt());
        dto.setUpdatedAt(todo.getUpdatedAt());

        return dto;
    }


    public TodoServices(TodoRepository todoRepository, UserRepository userRepository, UserServices userServices) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
    }

    //Lists  all todo items
    public List<TodoResponseDto> getTodos(int page, int size) {
        Pageable pageable=Pageable.ofSize(size).withPage(page);
        Page<Todo> pages = todoRepository.findAll(pageable);
        return pages.getContent().stream()
                .map(this::convertToDto)
                .toList();
    }

    //gettodos by username
    public List<TodoResponseDto> getTodosByUsername(String username) {
        Users user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }
        return user.getTodos().stream().map(this::convertToDto).toList();
    }

    //Create A New Todo
    public void createTodo(TodoRequestDto dto, String username) {

        Users user = userRepository.findByUsername(username);
        Todo todos=new Todo();
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        try {
            todos.setTitle(dto.getTitle());
            todos.setUsername(user.getUsername());
            todos.setDescription(dto.getDescription());
            todos.setStatus(Status.REMAINING);
            todos.setCreatedAt(LocalDateTime.now());
            todos.setUpdatedAt(LocalDateTime.now());
            Todo save = todoRepository.save(todos);
            user.getTodos().add(save);
            userRepository.save(user);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " ");
        }
    }

    //THIS IS TO DELETE TODO BY ID And USERNAME
    public void deleteTodos(String id, String username) {
        Users foundUser = userRepository.findByUsername(username);
        if (foundUser == null || !todoRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found or Todo does not exist");
        }
        foundUser.getTodos().removeIf(x -> x.get_id().equals(id));
        todoRepository.deleteById(id);
        userRepository.save(foundUser);

    }

    //THIS IS TO DELETE TODO BY TITLE
    public void deleteTodosByName(String username, String title) {
        Users foundUser = userRepository.findByUsername(username);
        Todo byTitle = todoRepository.findByTitle(title);
        if (!todoRepository.existsByTitle(title)) {
            throw new RuntimeException("Todo not found");
        }
        if (foundUser == null ) {
            throw new ResourceNotFoundException("User not found");
        }

        foundUser.getTodos().removeIf(x -> x.get_id().equals(byTitle.get_id()));
        todoRepository.deleteByTitle(title);
        userRepository.save(foundUser);
    }


    //DELETES ALL TODO ITEMS
    public void deleteAll(String username) {
        Users foundUser = userRepository.findByUsername(username);

        if (foundUser == null) {
            throw new ResourceNotFoundException("User not found or Todo does not exist");
        }
        foundUser.getTodos().clear();
        todoRepository.deleteAll();
        userRepository.save(foundUser);
    }


    //TO UPDATE TODO
    public void updateTodo(String id, Todo newtodo, String username) {
        Users foundUser = userRepository.findByUsername(username);
        if (foundUser == null || !todoRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found or Todo does not exist");
        }

        Optional<Todo> optionalTodo = todoRepository.findById(id);
        if (optionalTodo.isPresent()) {
            Todo oldTodo = optionalTodo.get();

            if (newtodo.getTitle() != null && !newtodo.getTitle().isBlank()) {
                oldTodo.setTitle(newtodo.getTitle());
            }
            if (newtodo.getDescription() != null && !newtodo.getDescription().isBlank()) {
                oldTodo.setDescription(newtodo.getDescription());
            }
            if (newtodo.getStatus() != null) {
                oldTodo.setStatus(newtodo.getStatus());
            }
            oldTodo.setUpdatedAt(LocalDateTime.now());
            todoRepository.save(oldTodo);
            // No need to save user as the todos list doesn't change here
        } else {
            throw new ResourceNotFoundException("Todo not found");
        }
    }

    public List<TodoResponseDto> getSortedTodos(String username, String sortBy, String order, LocalDate startDate, LocalDate endDate,Status status) {

        // Verify user exists
        Users byUsername = userRepository.findByUsername(username);
        if (byUsername == null) {
            throw new ResourceNotFoundException("User not found");
        }

        Sort sort = Sort.unsorted();
        if (sortBy != null && !sortBy.isBlank()) {
            sort = Sort.by(sortBy);
            sort = "desc".equalsIgnoreCase(order) ? sort.descending() : sort.ascending();
        }

        // Always query todoRepository directly (avoids @DBRef lazy-load issues)
        if (startDate != null && endDate != null) {
            LocalDateTime startDateTime = startDate.atStartOfDay();
            LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
            return todoRepository.findByUsernameAndCreatedAtBetween(
                    byUsername.getUsername(), startDateTime, endDateTime, sort).stream().map(this::convertToDto).toList();
        }
        if (status != null) {
            return todoRepository.findByUsernameAndStatus(byUsername.getUsername(),status,sort).stream().map(this::convertToDto).toList();
        }

        // No date filter — fetch all todos for this user with optional sort
        return todoRepository.findByUsername(byUsername.getUsername(), sort).stream().map(this::convertToDto).toList();
    }



}



