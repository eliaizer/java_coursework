package com.example.society.repository;

import com.example.society.model.Person;
import com.example.society.model.World;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PersonRepository extends JpaRepository<Person, Long> {
    List<Person> findByWorld(World world);
}
