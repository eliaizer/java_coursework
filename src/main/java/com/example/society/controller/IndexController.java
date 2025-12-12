package com.example.society.controller;

import com.example.society.model.World;
import com.example.society.repository.WorldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final WorldRepository worldRepository;

    @GetMapping("/")
    public String index(Model model) {
        List<World> worlds = worldRepository.findAll();
        model.addAttribute("worlds", worlds);
        model.addAttribute("newWorld", new World());
        return "index";
    }

    @PostMapping("/worlds")
    public String createWorld(@ModelAttribute("newWorld") World world) {
        if (world.getName() == null || world.getName().isBlank()) {
            world.setName("Новый мир");
        }
        worldRepository.save(world);
        return "redirect:/world/" + world.getId();
    }
}
