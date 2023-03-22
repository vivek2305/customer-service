package com.aern.customerservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String API_INFO_END_POINT = "/customer-service/swagger-ui.html";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorModel> methodArgumentNotValidException(MethodArgumentNotValidException exception) {

        Set<String> messages = new HashSet<>(exception.getBindingResult().getFieldErrorCount());
        messages.addAll(
                exception.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(fieldError -> String.format("%s='%s' : %s", fieldError.getField(), fieldError.getRejectedValue(), fieldError.getDefaultMessage()))
                        .collect(Collectors.toList()));
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorModel.builder()
                        .developerMessage(HttpStatus.BAD_REQUEST.getReasonPhrase())
                        .userMessage(messages.toString())
                        .errorCode(HttpStatus.BAD_REQUEST.value())
                        .moreInfo(API_INFO_END_POINT)
                        .build());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorModel> httpMethodNotAllowedException(HttpRequestMethodNotSupportedException ex){

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ErrorModel.builder()
                        .developerMessage(HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase())
                        .userMessage(ex.getMessage())
                        .errorCode(HttpStatus.METHOD_NOT_ALLOWED.value())
                        .moreInfo(API_INFO_END_POINT)
                        .build());

    }

    @ExceptionHandler(InvalidDataException.class)
    public ResponseEntity<ErrorModel> invalidDataException(InvalidDataException ex){

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorModel.builder()
                        .developerMessage(HttpStatus.BAD_REQUEST.getReasonPhrase())
                        .userMessage(ex.getMessage())
                        .errorCode(HttpStatus.BAD_REQUEST.value())
                        .moreInfo(API_INFO_END_POINT)
                        .build());

    }


    /*
    * 5th day he wil receive 20 chips
    * 10th day he wil receive 40 chips
    * 15th day he wil receive 80 chips
    * after 15 - 50 days he wil receive 80 chips
    * */
}
