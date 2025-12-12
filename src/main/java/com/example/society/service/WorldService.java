package com.example.society.service;

import com.example.society.model.*;
import com.example.society.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorldService {

    private final WorldRepository worldRepository;
    private final WeatherRepository weatherRepository;
    private final CityInfrastructureRepository cityInfrastructureRepository;
    private final CityTransportRepository cityTransportRepository;
    private final WorldJournalRepository worldJournalRepository;

    @Transactional(readOnly = true)
    public World getWorld(Long id) {
        return worldRepository.findById(id).orElseThrow();
    }

    @Transactional(readOnly = true)
    public List<WorldJournalEntry> getWorldJournal() {
        return worldJournalRepository.findAll();
    }

    @Transactional
    public World saveWorld(World world) {
        return worldRepository.save(world);
    }

    @Transactional
    public CityInfrastructure getOrCreateInfrastructure(World world) {
        return cityInfrastructureRepository.findByWorld(world)
                .orElseGet(() -> cityInfrastructureRepository.save(
                        CityInfrastructure.builder().world(world).quality(5).build()
                ));
    }

    @Transactional
    public CityTransport getOrCreateTransport(World world) {
        return cityTransportRepository.findByWorld(world)
                .orElseGet(() -> cityTransportRepository.save(
                        CityTransport.builder().world(world).quality(5).build()
                ));
    }

    @Transactional(readOnly = true)
    public Weather getCurrentWeather(World world) {
        return weatherRepository.findFirstByWorldAndCurrentWeatherTrue(world).orElse(null);
    }
}
