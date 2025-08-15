package com.lcwd.electronic.store.exceptions;

import com.lcwd.electronic.store.dtos.ApiResponseMessage;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final ResourceLoader resourceLoader;
    Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public GlobalExceptionHandler(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }
    //handler resource not found exception
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseMessage>  resourceNotFoundExceptionHandler(ResourceNotFoundException exception)
    {
     ApiResponseMessage response=   ApiResponseMessage.builder().message(exception.getMessage()).status(HttpStatus.NOT_FOUND).success(true).build();
    log.info("Exception Handler Invoked!!");
    return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
    }

    //BadApiRequest Exception
    @ExceptionHandler(BadApiRequest.class)
    public ResponseEntity<ApiResponseMessage>  handleBadApiRequest(BadApiRequest exception)
    {
        ApiResponseMessage response=   ApiResponseMessage.builder().message(exception.getMessage()).status(HttpStatus.BAD_REQUEST).success(false).build();
        log.info("Bad Api Request!!");
    return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
    }


    //MethodArguementNotValidException
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleMethodArguementNotValidException(MethodArgumentNotValidException exception)
    {
  List<ObjectError> allErrors= exception.getBindingResult().getAllErrors();
  Map<String,Object> response=   new HashMap<>();
  allErrors.forEach(error->{
      String message=   error.getDefaultMessage();
      String field=    ((FieldError)error).getField();
      log.info("Field '{}' has validation error: {}", field, message);
       response.put(field, message);
  });

  return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
    }

}
