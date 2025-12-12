package com.example.society.controller;

import com.example.society.model.Enums.LocationType;
import com.example.society.model.*;
import com.example.society.service.PersonService;
import com.example.society.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/people")
public class PersonController {

    private final PersonService personService;
    private final HomeRepository homeRepository;
    private final StudyPlaceRepository studyPlaceRepository;
    private final WorkPlaceRepository workPlaceRepository;
    private final WorldRepository worldRepository;

    @GetMapping
    public String listPeople(Model model) {
        List<Person> people = personService.getAllPersons();
        model.addAttribute("people", people);
        model.addAttribute("newPerson", new Person());
        model.addAttribute("homes", homeRepository.findAll());
        model.addAttribute("studyPlaces", studyPlaceRepository.findAll());
        model.addAttribute("workPlaces", workPlaceRepository.findAll());
        model.addAttribute("worlds", worldRepository.findAll());
        return "person-list";
    }

    @PostMapping
    public String createPerson(@ModelAttribute("newPerson") Person form,
                               @RequestParam(required = false) Long worldId,
                               @RequestParam(required = false) Long homeId,
                               @RequestParam(required = false) Long studyPlaceId,
                               @RequestParam(required = false) Long workPlaceId) {

        if (form.getMood() == 0) {
            form.setMood(50);
        }
        if (form.getSocialLevel() == 0) {
            form.setSocialLevel(50);
        }

        World world = null;
        if (worldId != null) {
            world = worldRepository.findById(worldId).orElse(null);
        }

        Home home = null;
        if (homeId != null) {
            home = homeRepository.findById(homeId).orElse(null);
            form.setHome(home);
            if (world == null && home != null) {
                world = home.getWorld();
            }
            form.setCurrentLocationType(LocationType.HOME);
        } else {
            form.setCurrentLocationType(LocationType.STREET);
        }

        StudyPlace sp = null;
        if (studyPlaceId != null) {
            sp = studyPlaceRepository.findById(studyPlaceId).orElse(null);
            form.setStudyPlace(sp);
            if (world == null && sp != null) {
                world = sp.getWorld();
            }
        }

        WorkPlace wp = null;
        if (workPlaceId != null) {
            wp = workPlaceRepository.findById(workPlaceId).orElse(null);
            form.setWorkPlace(wp);
            if (world == null && wp != null) {
                world = wp.getWorld();
            }
        }

        form.setWorld(world);

        personService.savePerson(form);
        return "redirect:/people";
    }

    @GetMapping("/{id}")
    public String viewPerson(@PathVariable Long id, Model model) {
        Person person = personService.getPerson(id);
        model.addAttribute("person", person);
        model.addAttribute("homes", homeRepository.findAll());
        model.addAttribute("studyPlaces", studyPlaceRepository.findAll());
        model.addAttribute("workPlaces", workPlaceRepository.findAll());
        model.addAttribute("locationTypes", LocationType.values());
        model.addAttribute("worlds", worldRepository.findAll());
        return "person-detail";
    }

    @PostMapping("/{id}")
    public String updatePerson(@PathVariable Long id, @ModelAttribute Person form,
                               @RequestParam(required = false) Long worldId,
                               @RequestParam(required = false) Long homeId,
                               @RequestParam(required = false) Long studyPlaceId,
                               @RequestParam(required = false) Long workPlaceId) {
        Person existing = personService.getPerson(id);
        existing.setName(form.getName());
        existing.setAge(form.getAge());
        existing.setMood(form.getMood());
        existing.setSocialLevel(form.getSocialLevel());
        existing.setLikesHome(form.isLikesHome());
        existing.setDislikesHome(form.isDislikesHome());
        existing.setLikesSun(form.isLikesSun());
        existing.setDislikesSun(form.isDislikesSun());
        existing.setLikesRain(form.isLikesRain());
        existing.setDislikesRain(form.isDislikesRain());
        existing.setLikesCloudy(form.isLikesCloudy());
        existing.setDislikesCloudy(form.isDislikesCloudy());
        existing.setLikesWind(form.isLikesWind());
        existing.setDislikesWind(form.isDislikesWind());
        existing.setCurrentLocationType(form.getCurrentLocationType());

        existing.setHome(homeId != null ? homeRepository.findById(homeId).orElse(null) : null);
        existing.setStudyPlace(studyPlaceId != null ? studyPlaceRepository.findById(studyPlaceId).orElse(null) : null);
        existing.setWorkPlace(workPlaceId != null ? workPlaceRepository.findById(workPlaceId).orElse(null) : null);

        World world = null;
        if (worldId != null) {
            world = worldRepository.findById(worldId).orElse(null);
        }
        existing.setWorld(world);

        personService.savePerson(existing);
        return "redirect:/people/" + id;
    }
}
