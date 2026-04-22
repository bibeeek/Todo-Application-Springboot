package com.pm.todoapplication.Repository;

import com.pm.todoapplication.Entity.Users;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface UserRepository extends MongoRepository<Users,String> {

    boolean existsByUsername(String username);
    Users findByUsername(String username);

    void deleteByUsername(String username);
}
