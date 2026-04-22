package com.pm.todoapplication.Repository;

import com.pm.todoapplication.Entity.Todo;
import com.pm.todoapplication.Enum.Status;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TodoRepository extends MongoRepository<Todo, String> {

    void deleteByTitle(String title);

    boolean existsByTitle(String title);

    Todo findByTitle(String title);

    List<Todo> findByUsernameAndCreatedAtBetween(String username, LocalDateTime startDate, LocalDateTime endDate, Sort sort);

    List<Todo> findByUsername(String username, Sort sort);

    List<Todo> findByUsernameAndStatus(String username, Status status, Sort sort);
}
