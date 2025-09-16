package org.example.day12todobackend.controller;

import org.example.day12todobackend.dto.TodoRequest;
import org.example.day12todobackend.dto.TodoResponse;
import org.example.day12todobackend.dto.mapper.TodoMapper;
import org.example.day12todobackend.entity.Todo;
import org.example.day12todobackend.service.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/todos")
public class TodoController {

    private final TodoService todoService;
    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public List<Todo> index() {
        return todoService.index();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse save(@RequestBody @Validated TodoRequest todoRequest) {
        return TodoMapper.toResponse(todoService.save(TodoMapper.toEntity(todoRequest)));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TodoResponse update(@PathVariable String id, @RequestBody @Validated TodoRequest todoRequest) {
        return TodoMapper.toResponse(todoService.update(id, TodoMapper.toEntity(todoRequest)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        todoService.delete(id);
    }
}
