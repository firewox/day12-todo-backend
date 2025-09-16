package org.example.day12todobackend.service;

import org.example.day12todobackend.entity.Todo;
import org.example.day12todobackend.exception.EmptyArgumentException;
import org.example.day12todobackend.repository.TodoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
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

    public Todo update(String id, Todo entity) {
        if ((Objects.isNull(entity.getText()) || entity.getText().isEmpty()) && (Objects.isNull(entity.getDone()) || !entity.getDone())) {
            throw new EmptyArgumentException("Incomplete Todo data!");
        }
        Optional<Todo> todo = todoRepository.findById(id);
        if (todo.isPresent()) {
            Todo exitTodo = todo.get();
            exitTodo.setText(entity.getText());
            exitTodo.setDone(entity.getDone());
            return todoRepository.save(exitTodo);
        }
        throw new IllegalArgumentException("Todo id not found!");
    }

    public void delete(String id) {
        Optional<Todo> todo = todoRepository.findById(id);
        if (todo.isPresent()) {
            todoRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Todo id not found!");
        }
    }
}
