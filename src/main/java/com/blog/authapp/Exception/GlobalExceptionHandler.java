package com.blog.authapp.Exception;

import com.blog.authapp.Dtos.ApiError;
import com.blog.authapp.Dtos.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
private final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(
            {UsernameNotFoundException.class,
                    BadCredentialsException.class,
                    CredentialsExpiredException.class,
           DisabledException.class})
    public ResponseEntity<ApiError> hanldeAuthException(Exception e, HttpServletRequest request){
        logger.info("Exception :{}",e.getClass().getName());
    var apiError=  ApiError.of(HttpStatus.BAD_REQUEST.value(), "Bad Request",e.getMessage(), request.getRequestURI());
      return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex)
    {
      ErrorResponse error=  new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND, "Resource Not Found");
     return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex)
    {
        ErrorResponse error=  new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST, "Bad Request");
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}
