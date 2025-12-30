package org.example.kenectinterview.controller;

import java.util.List;
import org.example.kenectinterview.api.ContactApi;
import org.example.kenectinterview.model.Contact;
import org.example.kenectinterview.service.ContactService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ContactController implements ContactApi {

    private final ContactService service;

    public ContactController(ContactService service) {
        this.service = service;
    }

    @Override
    public List<Contact> getAllContacts() {
        return service.getAllContacts();
    }
}
