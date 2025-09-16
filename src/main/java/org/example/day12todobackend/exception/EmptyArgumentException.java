package org.example.day12todobackend.exception;

public class EmptyArgumentException extends RuntimeException {
    public EmptyArgumentException(String message) {
        super(message);
    }
}
