package com.voting.service;

import com.voting.entity.ContactMessage;
import com.voting.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactService {
    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ContactMessage save(ContactMessage message) {
        if (message == null) throw new IllegalArgumentException("Contact form data is required.");
        if (blank(message.getName()) || blank(message.getEmail())
                || blank(message.getSubject()) || blank(message.getMessage())) {
            throw new IllegalArgumentException("Name, email, subject, and message are required.");
        }
        message.setName(message.getName().trim());
        message.setEmail(message.getEmail().trim().toLowerCase());
        message.setSubject(message.getSubject().trim());
        message.setMessage(message.getMessage().trim());
        if (message.getName().length() > 255 || message.getEmail().length() > 255
                || message.getSubject().length() > 255 || message.getMessage().length() > 2000) {
            throw new IllegalArgumentException("One or more contact fields exceed the allowed length.");
        }
        if (!message.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("A valid email address is required.");
        }
        message.setId(null);
        return repository.saveAndFlush(message);
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
