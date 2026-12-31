package com.credit.recommendations.main.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
@RestControllerAdvice
public class ExceptionController {


        @ExceptionHandler(ResponseStatusException.class)
        ResponseEntity<String> getResponseEntityStatusException(ResponseStatusException e) {
            return new ResponseEntity<>(e.getMessage(), e.getStatusCode());
        }
}
