package com.example.society.repository;

import com.example.society.model.Person;
import com.example.society.model.SocialConnection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SocialConnectionRepository extends JpaRepository<SocialConnection, Long> {
    List<SocialConnection> findByFromPerson(Person person);
    List<SocialConnection> findByToPerson(Person person);
}
