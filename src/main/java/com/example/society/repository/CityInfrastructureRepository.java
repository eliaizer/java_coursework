package com.example.society.repository;

import com.example.society.model.CityInfrastructure;
import com.example.society.model.World;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CityInfrastructureRepository extends JpaRepository<CityInfrastructure, Long> {
    Optional<CityInfrastructure> findByWorld(World world);
}
