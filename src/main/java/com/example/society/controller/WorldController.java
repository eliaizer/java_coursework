package com.example.society.controller;

import com.example.society.model.*;
import com.example.society.service.WorldService;
import com.example.society.service.SimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/world")
public class WorldController {

    private final WorldService worldService;
    private final SimulationService simulationService;

    @GetMapping("/{id}")
    public String viewWorld(@PathVariable Long id, Model model) {
        World world = worldService.getWorld(id);
        CityInfrastructure infra = worldService.getOrCreateInfrastructure(world);
        CityTransport transport = worldService.getOrCreateTransport(world);
        Weather weather = worldService.getCurrentWeather(world);
        List<WorldJournalEntry> journal = worldService.getWorldJournal();

        model.addAttribute("world", world);
        model.addAttribute("infrastructure", infra);
        model.addAttribute("transport", transport);
        model.addAttribute("weather", weather);
        model.addAttribute("journal", journal);
        return "world";
    }

    @PostMapping("/{id}")
    public String updateWorld(@PathVariable Long id,
                              @ModelAttribute("world") World worldForm) {
        worldForm.setId(id);
        worldService.saveWorld(worldForm);
        return "redirect:/world/" + id;
    }

    @PostMapping("/{id}/simulate")
    public String simulate(@PathVariable Long id) {
        simulationService.simulateStep(id);
        return "redirect:/world/" + id;
    }
}
