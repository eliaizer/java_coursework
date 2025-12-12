package com.example.society.service;

import com.example.society.model.Person;
import com.example.society.model.PersonJournalEntry;
import com.example.society.model.SocialConnection;
import com.example.society.repository.PersonJournalRepository;
import com.example.society.repository.PersonRepository;
import com.example.society.repository.SocialConnectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final PersonJournalRepository personJournalRepository;
    private final SocialConnectionRepository socialConnectionRepository;

    @Transactional(readOnly = true)
    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Person getPerson(Long id) {
        return personRepository.findById(id).orElseThrow();
    }

    @Transactional
    public Person savePerson(Person p) {
        if (p.getMood() < 0 || p.getMood() > 100) {
            p.setMood(Math.max(0, Math.min(100, p.getMood())));
        }
        if (p.getSocialLevel() < 0 || p.getSocialLevel() > 100) {
            p.setSocialLevel(Math.max(0, Math.min(100, p.getSocialLevel())));
        }
        return personRepository.save(p);
    }

    @Transactional(readOnly = true)
    public List<PersonJournalEntry> getJournal(Person person) {
        return personJournalRepository.findByPersonOrderByTimestampDesc(person);
    }

    @Transactional(readOnly = true)
    public List<SocialConnection> getConnections(Person person) {
        List<SocialConnection> result = new ArrayList<>();
        result.addAll(socialConnectionRepository.findByFromPerson(person));
        result.addAll(socialConnectionRepository.findByToPerson(person));
        return result;
    }
}
