package com.aern.customerservice.exception;

public class InvalidDataException extends RuntimeException{

    String message;

    /**
     * Constructs a new runtime exception with the specified detail message.
     * The cause is not initialized, and may subsequently be initialized by a
     * call to {@link #initCause}.
     *
     * @param message the detail message. The detail message is saved for
     *                later retrieval by the {@link #getMessage()} method.
     */
    public InvalidDataException(String message, String message1) {
        super(message);
        this.message = message1;
    }
}
