package com.example.society.repository;

import com.example.society.model.Person;
import com.example.society.model.PersonJournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PersonJournalRepository extends JpaRepository<PersonJournalEntry, Long> {
    List<PersonJournalEntry> findByPersonOrderByTimestampDesc(Person person);
}
