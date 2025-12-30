package org.example.kenectinterview.service.impl;

import java.util.List;
import org.example.kenectinterview.client.KenectLabsClient;
import org.example.kenectinterview.model.Contact;
import org.example.kenectinterview.service.ContactService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ContactServiceImpl implements ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactServiceImpl.class);

    private final KenectLabsClient client;

    public ContactServiceImpl(KenectLabsClient client) {
        this.client = client;
    }

    @Override
    public List<Contact> getAllContacts() {
        log.info("Retrieving all contacts");
        return client.fetchAllContacts();
    }
}
