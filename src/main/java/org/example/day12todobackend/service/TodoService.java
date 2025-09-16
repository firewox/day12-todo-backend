package org.example.day12todobackend.service;

import org.example.day12todobackend.entity.Todo;
import org.example.day12todobackend.repository.TodoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }
    public List<Todo> index() {
        return todoRepository.findAll();
    }
}
