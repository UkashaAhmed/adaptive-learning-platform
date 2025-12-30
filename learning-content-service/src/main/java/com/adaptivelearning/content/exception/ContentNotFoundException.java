package com.adaptivelearning.content.exception;

/**
 * Exception thrown when requested learning content is not found
 */
public class ContentNotFoundException extends RuntimeException {

    public ContentNotFoundException(String message) {
        super(message);
    }

    public ContentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}