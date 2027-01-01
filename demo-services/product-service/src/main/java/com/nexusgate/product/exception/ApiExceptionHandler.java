package com.nexusgate.product.exception;
import java.time.Instant;
import java.util.Map;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(EntityNotFoundException.class) ResponseEntity<?> notFound(EntityNotFoundException e){return ResponseEntity.status(404).body(Map.of("timestamp",Instant.now(),"status",404,"code","NOT_FOUND","message",e.getMessage()));}
 @ExceptionHandler({IllegalArgumentException.class,MethodArgumentNotValidException.class}) ResponseEntity<?> badRequest(Exception e){String msg=e instanceof MethodArgumentNotValidException v?v.getBindingResult().getFieldErrors().stream().map(x->x.getField()+" "+x.getDefaultMessage()).findFirst().orElse("Invalid request"):e.getMessage();return ResponseEntity.badRequest().body(Map.of("timestamp",Instant.now(),"status",400,"code","INVALID_REQUEST","message",msg));}
}
