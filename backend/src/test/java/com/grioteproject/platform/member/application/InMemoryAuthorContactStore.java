package com.grioteproject.platform.member.application;

import com.grioteproject.platform.member.domain.port.AuthorContactStore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class InMemoryAuthorContactStore implements AuthorContactStore {

    private record Contact(Long sender, Long author, Instant at) {
    }

    private final List<Contact> contacts = new ArrayList<>();

    public int count() {
        return contacts.size();
    }

    @Override
    public void record(Long senderId, Long authorId, Instant at) {
        contacts.add(new Contact(senderId, authorId, at));
    }

    @Override
    public long countBySenderSince(Long senderId, Instant since) {
        return contacts.stream().filter(c -> c.sender().equals(senderId) && !c.at().isBefore(since)).count();
    }

    @Override
    public long countBetweenSince(Long senderId, Long authorId, Instant since) {
        return contacts.stream().filter(c -> c.sender().equals(senderId) && c.author().equals(authorId) && !c.at().isBefore(since)).count();
    }
}
