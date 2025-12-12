package com.example.society.repository;

import com.example.society.model.WorldJournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorldJournalRepository extends JpaRepository<WorldJournalEntry, Long> {
}
