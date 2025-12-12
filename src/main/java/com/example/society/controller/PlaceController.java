package com.example.society.controller;

import com.example.society.model.Home;
import com.example.society.model.StudyPlace;
import com.example.society.model.WorkPlace;
import com.example.society.model.World;
import com.example.society.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/places")
public class PlaceController {

    private final HomeRepository homeRepository;
    private final StudyPlaceRepository studyPlaceRepository;
    private final WorkPlaceRepository workPlaceRepository;
    private final WorldRepository worldRepository;

    @GetMapping
    public String listPlaces(Model model) {
        model.addAttribute("homes", homeRepository.findAll());
        model.addAttribute("studyPlaces", studyPlaceRepository.findAll());
        model.addAttribute("workPlaces", workPlaceRepository.findAll());
        model.addAttribute("newHome", new Home());
        model.addAttribute("newStudyPlace", new StudyPlace());
        model.addAttribute("newWorkPlace", new WorkPlace());
        model.addAttribute("worlds", worldRepository.findAll());
        return "places";
    }

    @PostMapping("/home")
    public String createHome(@ModelAttribute("newHome") Home home,
                             @RequestParam(required = false) Long worldId) {
        World world = null;
        if (worldId != null) {
            world = worldRepository.findById(worldId).orElse(null);
        }
        home.setWorld(world);
        homeRepository.save(home);
        return "redirect:/places";
    }

    @PostMapping("/study")
    public String createStudyPlace(@ModelAttribute("newStudyPlace") StudyPlace place,
                                   @RequestParam(required = false) Long worldId) {
        World world = null;
        if (worldId != null) {
            world = worldRepository.findById(worldId).orElse(null);
        }
        place.setWorld(world);
        studyPlaceRepository.save(place);
        return "redirect:/places";
    }

    @PostMapping("/work")
    public String createWorkPlace(@ModelAttribute("newWorkPlace") WorkPlace place,
                                  @RequestParam(required = false) Long worldId) {
        World world = null;
        if (worldId != null) {
            world = worldRepository.findById(worldId).orElse(null);
        }
        place.setWorld(world);
        workPlaceRepository.save(place);
        return "redirect:/places";
    }
}
