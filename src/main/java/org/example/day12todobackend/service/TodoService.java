package org.example.day12todobackend.service;

import org.example.day12todobackend.entity.Todo;
import org.example.day12todobackend.exception.EmptyArgumentException;
import org.example.day12todobackend.repository.TodoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }
    public List<Todo> index() {
        return todoRepository.findAll();
    }

    public Todo save(Todo todo) {
        if ((Objects.isNull(todo.getText()) || todo.getText().isEmpty()) && (Objects.isNull(todo.getDone()) || !todo.getDone())) {
            throw new EmptyArgumentException("Todo is empty!");
        }
        if (todo.getDone() == null) {
            todo.setDone(false);
        }
        todo.setId(UUID.randomUUID().toString());
        return todoRepository.save(todo);
    }
}
