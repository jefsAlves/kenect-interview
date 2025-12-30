package org.example.kenectinterview.model;

import java.util.List;
import org.example.kenectinterview.exception.PaginationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

public record PageResult<T>(List<T> contacts, int currentPage, int totalPages) {

    public boolean hasNext() {
        return currentPage < totalPages;
    }

    public int nextPage() {
        if (!hasNext()) {
            throw new IllegalStateException("No next page available");
        }
        return currentPage + 1;
    }

    public static <T> PageResult<T> from(ResponseEntity<List<T>> response) {
        if (response == null) {
            throw new PaginationException("Response entity cannot be null");
        }

        HttpHeaders headers = response.getHeaders();
        List<T> body = response.getBody();

        if (body == null) {
            throw new PaginationException("Response body cannot be null");
        }

        String currentPageHeader = headers.getFirst("Current-Page");
        String totalPagesHeader = headers.getFirst("Total-Pages");

        if (currentPageHeader == null || totalPagesHeader == null) {
            throw new PaginationException(
                    "Missing required pagination headers: Current-Page or Total-Pages");
        }

        try {
            int currentPage = Integer.parseInt(currentPageHeader);
            int totalPages = Integer.parseInt(totalPagesHeader);

            return new PageResult<>(body, currentPage, totalPages);
        } catch (NumberFormatException e) {
            throw new PaginationException("Invalid pagination header format", e);
        }
    }
}
