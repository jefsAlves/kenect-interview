package org.example.kenectinterview.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.example.kenectinterview.model.Contact;
import org.springframework.web.bind.annotation.GetMapping;

@Tag(name = "Contacts", description = "Contacts aggregation API")
public interface ContactApi {

    @GetMapping("/contacts")
    @Operation(
            summary = "Get all contacts",
            description = "Retrieves all contacts aggregated from Kenect Labs API",
            responses = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Successfully retrieved contacts",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = Contact.class))),
                @ApiResponse(responseCode = "500", description = "Internal server error"),
                @ApiResponse(responseCode = "502", description = "External API error")
            })
    List<Contact> getAllContacts();
}
