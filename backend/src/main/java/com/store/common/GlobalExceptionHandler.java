
package com.store.common;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.store.exceptions.UserNotFoundException;
import com.store.response.APIResponse;
import com.store.response.APIResponseBuilder;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<APIResponse<Void>> handleNotFoundError(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(APIResponseBuilder.error(HttpStatus.NOT_FOUND.value(), "Student Not Found!"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIResponse<Void>> handleInternalServerError(Exception ex) {
        Map<String, String> response = new HashMap<String, String>();
        response.put("error", "Internal Server Error");
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(APIResponseBuilder.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server Error!"));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<APIResponse<Void>> handleNoResourceFoundError(NoResourceFoundException ex) {
        Map<String, String> response = new HashMap<String, String>();
        response.put("error", "No Such Resource Found");
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(APIResponseBuilder.error(HttpStatus.NOT_FOUND.value(), "Resource Not Found!"));
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<APIResponse<Void>> handleUsernameNotFoundError(UsernameNotFoundException ex) {
        Map<String, String> response = new HashMap<String, String>();
        response.put("error", "No Such User Found");
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(APIResponseBuilder.error(HttpStatus.NOT_FOUND.value(), "User Not Found!"));
    }
}
