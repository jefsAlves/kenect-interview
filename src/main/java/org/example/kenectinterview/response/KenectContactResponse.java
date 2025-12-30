package org.example.kenectinterview.response;

import java.time.Instant;

public record KenectContactResponse(
        Long id, String name, String email, Instant createdAt, Instant updatedAt) {}
