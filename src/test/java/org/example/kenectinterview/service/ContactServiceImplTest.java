package org.example.kenectinterview.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import org.example.kenectinterview.client.KenectLabsClient;
import org.example.kenectinterview.model.Contact;
import org.example.kenectinterview.service.impl.ContactServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContactServiceImplTest {

    @Mock private KenectLabsClient client;

    @InjectMocks private ContactServiceImpl service;

    private List<Contact> testContacts;

    @BeforeEach
    void setUp() {
        testContacts =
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
                                Instant.now()));
    }

    @Test
    void getAllContacts_shouldReturnContactsFromClient() {
        when(client.fetchAllContacts()).thenReturn(testContacts);

        List<Contact> result = service.getAllContacts();

        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(testContacts);
        verify(client).fetchAllContacts();
    }

    @Test
    void getAllContacts_shouldReturnEmptyListWhenNoContacts() {
        when(client.fetchAllContacts()).thenReturn(List.of());

        List<Contact> result = service.getAllContacts();

        assertThat(result).isEmpty();
        verify(client).fetchAllContacts();
    }
}
