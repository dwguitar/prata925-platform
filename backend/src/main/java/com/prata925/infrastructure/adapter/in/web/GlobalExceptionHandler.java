package com.prata925.infrastructure.adapter.in.web;

import com.prata925.domain.exception.BadRequestException;
import com.prata925.domain.exception.ConflictException;
import com.prata925.domain.exception.DomainException;
import com.prata925.domain.exception.NotFoundException;
import com.prata925.domain.exception.UnauthorizedException;
import com.prata925.infrastructure.adapter.in.web.dto.ErrorResponse;
import io.micrometer.core.instrument.Counter;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Counter http5xxCounter;
    private final Counter httpTotalCounter;

    public GlobalExceptionHandler(Counter http5xxCounter, Counter httpTotalCounter) {
        this.http5xxCounter = http5xxCounter;
        this.httpTotalCounter = httpTotalCounter;
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(NotFoundException ex) {
        httpTotalCounter.increment();
        return build(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler({BadRequestException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponse> badRequest(Exception ex) {
        httpTotalCounter.increment();
        String message = ex instanceof DomainException de ? de.getMessage() : "Requisição inválida";
        ErrorResponse body = new ErrorResponse();
        body.setCode("BAD_REQUEST");
        body.setMessage(message);
        body.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> unauthorized(UnauthorizedException ex) {
        httpTotalCounter.increment();
        return build(HttpStatus.UNAUTHORIZED, ex);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> conflict(ConflictException ex) {
        httpTotalCounter.increment();
        return build(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> generic(Exception ex) {
        httpTotalCounter.increment();
        http5xxCounter.increment();
        ErrorResponse body = new ErrorResponse();
        body.setCode("INTERNAL_ERROR");
        body.setMessage("Erro interno");
        body.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, DomainException ex) {
        ErrorResponse body = new ErrorResponse();
        body.setCode(ex.code());
        body.setMessage(ex.getMessage());
        body.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.status(status).body(body);
    }
}
