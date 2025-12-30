package org.example.kenectinterview.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import org.example.kenectinterview.model.Contact;
import org.example.kenectinterview.service.ContactService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContactController.class)
class ContactControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private ContactService contactService;

    @Test
    void getAllContacts_shouldReturnAllContacts() throws Exception {
        List<Contact> contacts =
                List.of(
                        new Contact(
                                1L,
                                "John Doe",
                                "john@example.com",
                                "KENECT_LABS",
                                Instant.now(),
                                Instant.now()),
                        new Contact(
                                2L,
                                "Jane Smith",
                                "jane@example.com",
                                "KENECT_LABS",
                                Instant.now(),
                                Instant.now()),
                        new Contact(
                                3L,
                                "Bob Johnson",
                                "bob@example.com",
                                "KENECT_LABS",
                                Instant.now(),
                                Instant.now()));

        when(contactService.getAllContacts()).thenReturn(contacts);

        mockMvc.perform(get("/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[0].email").value("john@example.com"))
                .andExpect(jsonPath("$[0].source").value("KENECT_LABS"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Jane Smith"))
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[2].name").value("Bob Johnson"));
    }

    @Test
    void getAllContacts_shouldReturnEmptyListWhenNoContacts() throws Exception {
        when(contactService.getAllContacts()).thenReturn(List.of());

        mockMvc.perform(get("/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
