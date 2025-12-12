package com.example.society.repository;

import com.example.society.model.StudyPlace;
import com.example.society.model.World;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyPlaceRepository extends JpaRepository<StudyPlace, Long> {
    List<StudyPlace> findByWorld(World world);
}
