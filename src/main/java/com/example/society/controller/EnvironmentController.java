package com.example.society.controller;

import com.example.society.model.CityInfrastructure;
import com.example.society.model.CityTransport;
import com.example.society.model.World;
import com.example.society.repository.CityInfrastructureRepository;
import com.example.society.repository.CityTransportRepository;
import com.example.society.repository.WorldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/environment")
public class EnvironmentController {

    private final WorldRepository worldRepository;
    private final CityInfrastructureRepository cityInfrastructureRepository;
    private final CityTransportRepository cityTransportRepository;

    @PostMapping("/{worldId}/infrastructure")
    public String updateInfrastructure(@PathVariable Long worldId,
                                       @ModelAttribute CityInfrastructure form) {
        World world = worldRepository.findById(worldId).orElseThrow();
        CityInfrastructure infra = cityInfrastructureRepository.findByWorld(world)
                .orElse(CityInfrastructure.builder().world(world).build());
        infra.setQuality(form.getQuality());
        cityInfrastructureRepository.save(infra);
        return "redirect:/world/" + worldId;
    }

    @PostMapping("/{worldId}/transport")
    public String updateTransport(@PathVariable Long worldId,
                                  @ModelAttribute CityTransport form) {
        World world = worldRepository.findById(worldId).orElseThrow();
        CityTransport transport = cityTransportRepository.findByWorld(world)
                .orElse(CityTransport.builder().world(world).build());
        transport.setQuality(form.getQuality());
        cityTransportRepository.save(transport);
        return "redirect:/world/" + worldId;
    }
}
