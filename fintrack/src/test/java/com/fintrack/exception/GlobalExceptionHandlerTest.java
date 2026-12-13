package com.fintrack.exception;

import com.fintrack.common.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleValidationExceptions_shouldReturnBadRequestWithErrors() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "test");
        bindingResult.addError(new FieldError("test", "amount", "Amount must be greater than zero"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiResponse> response = handler.handleValidationExceptions(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals("Validation failed", response.getBody().message());
        assertNotNull(response.getBody().errors());
        assertEquals(1, response.getBody().errors().size());
        assertEquals("amount", response.getBody().errors().get(0).field());
        assertEquals("Amount must be greater than zero", response.getBody().errors().get(0).message());
    }

    @Test
    void handleConstraintViolation_shouldReturnBadRequestWithErrors() {
        ConstraintViolation<String> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn("Unsupported currency");
        jakarta.validation.Path path = mock(jakarta.validation.Path.class);
        when(path.toString()).thenReturn("currency");
        when(violation.getPropertyPath()).thenReturn(path);

        ConstraintViolationException ex = new ConstraintViolationException(
                "Constraint violation", Set.of(violation)
        );

        ResponseEntity<ApiResponse> response = handler.handleConstraintViolation(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals("Validation failed", response.getBody().message());
    }

    @Test
    void handleIllegalArgument_shouldReturnBadRequest() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid input");

        ResponseEntity<ApiResponse> response = handler.handleIllegalArgument(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals("Invalid input", response.getBody().message());
    }

    @Test
    void handleRuntimeException_shouldReturnInternalServerError() {
        RuntimeException ex = new RuntimeException("Database error");

        ResponseEntity<ApiResponse> response = handler.handleRuntimeException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertTrue(response.getBody().message().contains("Database error"));
    }

    @Test
    void handleGeneralException_shouldReturnInternalServerError() {
        Exception ex = new Exception("Unexpected error");

        ResponseEntity<ApiResponse> response = handler.handleGeneralException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals("An unexpected error occurred", response.getBody().message());
    }

    @Test
    void apiResponse_success_shouldCreateValidResponse() {
        ApiResponse response = ApiResponse.success("Created", new Object());

        assertTrue(response.success());
        assertEquals("Created", response.message());
        assertNotNull(response.data());
        assertNotNull(response.timestamp());
        assertNull(response.errors());
    }

    @Test
    void apiResponse_error_shouldCreateValidErrorResponse() {
        ApiResponse response = ApiResponse.error("Error message");

        assertFalse(response.success());
        assertEquals("Error message", response.message());
        assertNull(response.data());
        assertNull(response.errors());
    }

    @Test
    void apiResponse_validationError_shouldCreateResponseWithErrors() {
        List<ApiResponse.ErrorDetail> errors = List.of(
                new ApiResponse.ErrorDetail("field1", "Error 1"),
                new ApiResponse.ErrorDetail("field2", "Error 2")
        );
        ApiResponse response = ApiResponse.validationError("Validation failed", errors);

        assertFalse(response.success());
        assertEquals("Validation failed", response.message());
        assertNotNull(response.errors());
        assertEquals(2, response.errors().size());
        assertEquals("field1", response.errors().get(0).field());
        assertEquals("Error 1", response.errors().get(0).message());
    }
}
