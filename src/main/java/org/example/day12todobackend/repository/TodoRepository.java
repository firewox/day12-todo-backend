package org.example.day12todobackend.repository;

import org.example.day12todobackend.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TodoRepository extends JpaRepository<Todo, String> {
    Todo save(Todo todo);
}
