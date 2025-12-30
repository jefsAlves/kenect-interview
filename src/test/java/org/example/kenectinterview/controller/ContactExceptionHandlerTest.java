package org.example.kenectinterview.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.example.kenectinterview.exception.ExternalApiException;
import org.example.kenectinterview.exception.PaginationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class ContactExceptionHandlerTest {

    private ContactExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new ContactExceptionHandler();
    }

    @Test
    void handleExternalApiException_shouldReturnBadGateway() {
        ExternalApiException exception = new ExternalApiException("API is down");

        ProblemDetail problemDetail = exceptionHandler.handleExternalApiException(exception);

        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY.value());
        assertThat(problemDetail.getTitle()).isEqualTo("External API Error");
        assertThat(problemDetail.getDetail()).isEqualTo("API is down");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }

    @Test
    void handlePaginationException_shouldReturnInternalServerError() {
        PaginationException exception = new PaginationException("Invalid page header");

        ProblemDetail problemDetail = exceptionHandler.handlePaginationException(exception);

        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Pagination Error");
        assertThat(problemDetail.getDetail()).isEqualTo("Invalid page header");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }

    @Test
    void handleGenericException_shouldReturnInternalServerError() {
        Exception exception = new RuntimeException("Unexpected error");

        ProblemDetail problemDetail = exceptionHandler.handleGenericException(exception);

        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Internal Server Error");
        assertThat(problemDetail.getDetail()).isEqualTo("An unexpected error occurred");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }
}
