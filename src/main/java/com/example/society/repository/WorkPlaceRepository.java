package com.example.society.repository;

import com.example.society.model.WorkPlace;
import com.example.society.model.World;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkPlaceRepository extends JpaRepository<WorkPlace, Long> {
    List<WorkPlace> findByWorld(World world);
}
