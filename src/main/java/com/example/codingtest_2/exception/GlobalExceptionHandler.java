package com.example.codingtest_2.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler
{
    @ExceptionHandler(BusNotFoundException.class)
    public ResponseEntity<Map<String,Object>> BusNotFoundException( BusNotFoundException ex)
    {
        Map<String, Object> newMap = new HashMap<>();
        newMap.put("timestamp", LocalDateTime.now());
        newMap.put("error","BusNotFoundException");
        newMap.put("message","No Bus found in these details");
        return new ResponseEntity<>(newMap, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<Map<String,Object>> InvalidInputException( InvalidInputException ex)
    {
        Map<String, Object> newMap = new HashMap<>();
        newMap.put("timestamp", LocalDateTime.now());
        newMap.put("error","InvalidInputException");
        newMap.put("message","please enter proper details because it is InvalidInput details");
        return new ResponseEntity<>(newMap, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<Map<String,Object>> ReservationNotFoundException( ReservationNotFoundException ex)
    {
        Map<String, Object> newMap = new HashMap<>();
        newMap.put("timestamp", LocalDateTime.now());
        newMap.put("error","ReservationNotFoundException");
        newMap.put("message","No Reservations found by these details");
        return new ResponseEntity<>(newMap, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(SeatsNotAvailableException.class)
    public ResponseEntity<Map<String,Object>> SeatsNotAvailableException(SeatsNotAvailableException ex)
    {
        Map<String, Object> newMap = new HashMap<>();
        newMap.put("timestamp", LocalDateTime.now());
        newMap.put("error","SeatsNotAvailableException");
        newMap.put("message","No seats found by these details");
        return new ResponseEntity<>(newMap, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> globalExceptionHandler(Exception ex)
    {
        Map<String,Object> errResponse = new HashMap<>();
        errResponse.put("message", "This is a Global exception");
        errResponse.put("error", "Internal Server Error");
        errResponse.put("type", ex.getClass().getSimpleName());
        errResponse.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        errResponse.put("timestamp", java.time.LocalDateTime.now());
        return new ResponseEntity<>(errResponse, HttpStatus.INTERNAL_SERVER_ERROR);    }

}
