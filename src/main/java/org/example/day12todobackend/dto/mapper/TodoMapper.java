package org.example.day12todobackend.dto.mapper;

import org.example.day12todobackend.dto.TodoRequest;
import org.example.day12todobackend.dto.TodoResponse;
import org.example.day12todobackend.entity.Todo;
import org.springframework.stereotype.Component;

@Component
public class TodoMapper {
    public static Todo toEntity(TodoRequest todoRequest) {
        return new Todo(todoRequest.getId(), todoRequest.getText(), todoRequest.getDone());
    }

    public static TodoResponse toResponse(Todo todo) {
        return new TodoResponse(todo.getId(), todo.getText(), todo.getDone());
    }
}
