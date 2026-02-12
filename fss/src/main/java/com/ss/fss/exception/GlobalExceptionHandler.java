package com.ss.fss.exception;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final static Logger logger = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(Except4Support.class)
    public ResponseEntity<String> handleSystemError(HttpServletRequest req, Except4Support ex) {

        logger.severe("[--SYSTEM ERROR--]" + "Unexpected error: " + ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ex.getMessage4User());
    }

    @ExceptionHandler({
            NoResourceFoundException.class,
            NoHandlerFoundException.class
    })
    public ResponseEntity<String> handleNotFound(Exception ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Ресурс не найден");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleUnknown(Exception ex) {

        long errorId = System.currentTimeMillis();

        logger.severe("[--SYSTEM ERROR--]" + "Unexpected error: " + ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Произошла непредвиденная ошибка.");
    }
}
