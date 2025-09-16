package org.example.day12todobackend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table
@Getter
@Setter
public class Todo {
    @Id
    private String id;
    private String text;
    private Boolean done;

    public Todo(String id, String text, Boolean done) {
        this.id = id;
        this.text = text;
        this.done = done;
    }

    public Todo() {
    }
    @PrePersist
   private void ensureId() {
        if (this.id == null)
            this.id = UUID.randomUUID().toString();
    }
}
