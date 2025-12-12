package com.example.society.repository;

import com.example.society.model.CityTransport;
import com.example.society.model.World;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CityTransportRepository extends JpaRepository<CityTransport, Long> {
    Optional<CityTransport> findByWorld(World world);
}
