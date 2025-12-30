package org.example.kenectinterview.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import org.example.kenectinterview.exception.PaginationException;
import org.example.kenectinterview.response.KenectContactResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class PageResultTest {

    @Test
    void from_shouldCreatePageResultFromValidResponse() {
        List<KenectContactResponse> contacts =
                List.of(
                        new KenectContactResponse(
                                1L, "John", "john@example.com", Instant.now(), Instant.now()));

        HttpHeaders headers = new HttpHeaders();
        headers.add("Current-Page", "1");
        headers.add("Total-Pages", "5");

        ResponseEntity<List<KenectContactResponse>> response =
                new ResponseEntity<>(contacts, headers, HttpStatus.OK);

        PageResult<KenectContactResponse> result = PageResult.from(response);

        assertThat(result.currentPage()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(5);
        assertThat(result.contacts()).hasSize(1);
        assertThat(result.hasNext()).isTrue();
    }

    @Test
    void from_shouldThrowExceptionWhenResponseIsNull() {
        assertThatThrownBy(() -> PageResult.from(null))
                .isInstanceOf(PaginationException.class)
                .hasMessage("Response entity cannot be null");
    }

    @Test
    void from_shouldThrowExceptionWhenBodyIsNull() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Current-Page", "1");
        headers.add("Total-Pages", "5");

        ResponseEntity<List<KenectContactResponse>> response =
                new ResponseEntity<>(null, headers, HttpStatus.OK);

        assertThatThrownBy(() -> PageResult.from(response))
                .isInstanceOf(PaginationException.class)
                .hasMessage("Response body cannot be null");
    }

    @Test
    void from_shouldThrowExceptionWhenHeadersAreMissing() {
        List<KenectContactResponse> contacts =
                List.of(
                        new KenectContactResponse(
                                1L, "John", "john@example.com", Instant.now(), Instant.now()));

        ResponseEntity<List<KenectContactResponse>> response =
                new ResponseEntity<>(contacts, new HttpHeaders(), HttpStatus.OK);

        assertThatThrownBy(() -> PageResult.from(response))
                .isInstanceOf(PaginationException.class)
                .hasMessage("Missing required pagination headers: Current-Page or Total-Pages");
    }

    @Test
    void from_shouldThrowExceptionWhenHeadersAreInvalid() {
        List<KenectContactResponse> contacts =
                List.of(
                        new KenectContactResponse(
                                1L, "John", "john@example.com", Instant.now(), Instant.now()));

        HttpHeaders headers = new HttpHeaders();
        headers.add("Current-Page", "invalid");
        headers.add("Total-Pages", "5");

        ResponseEntity<List<KenectContactResponse>> response =
                new ResponseEntity<>(contacts, headers, HttpStatus.OK);

        assertThatThrownBy(() -> PageResult.from(response))
                .isInstanceOf(PaginationException.class)
                .hasMessage("Invalid pagination header format");
    }

    @Test
    void hasNext_shouldReturnTrueWhenMorePagesAvailable() {
        PageResult<String> pageResult = new PageResult<>(List.of("a", "b"), 1, 3);

        assertThat(pageResult.hasNext()).isTrue();
    }

    @Test
    void hasNext_shouldReturnFalseWhenOnLastPage() {
        PageResult<String> pageResult = new PageResult<>(List.of("a", "b"), 3, 3);

        assertThat(pageResult.hasNext()).isFalse();
    }

    @Test
    void nextPage_shouldReturnNextPageNumber() {
        PageResult<String> pageResult = new PageResult<>(List.of("a", "b"), 1, 3);

        assertThat(pageResult.nextPage()).isEqualTo(2);
    }

    @Test
    void nextPage_shouldThrowExceptionWhenNoNextPage() {
        PageResult<String> pageResult = new PageResult<>(List.of("a", "b"), 3, 3);

        assertThatThrownBy(pageResult::nextPage)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No next page available");
    }
}
