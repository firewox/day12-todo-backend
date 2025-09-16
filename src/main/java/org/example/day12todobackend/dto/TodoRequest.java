package org.example.day12todobackend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TodoRequest {

    private String id;
    private String text;
    private Boolean done;

    public TodoRequest(String id, String text, Boolean done) {
        this.id = id;
        this.text = text;
        this.done = done;
    }
}
