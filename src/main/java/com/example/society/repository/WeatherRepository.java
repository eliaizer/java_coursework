package com.example.society.repository;

import com.example.society.model.Weather;
import com.example.society.model.World;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WeatherRepository extends JpaRepository<Weather, Long> {
    Optional<Weather> findFirstByWorldAndCurrentWeatherTrue(World world);
}
