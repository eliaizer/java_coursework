package com.example.society.controller;

import com.example.society.model.Person;
import com.example.society.service.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/people")
public class PersonExtraController {

    private final PersonService personService;

    @GetMapping("/{id}/journal")
    public String viewJournal(@PathVariable Long id, Model model) {
        Person person = personService.getPerson(id);
        model.addAttribute("person", person);
        model.addAttribute("journal", personService.getJournal(person));
        return "person-journal";
    }

    @GetMapping("/{id}/connections")
    public String viewConnections(@PathVariable Long id, Model model) {
        Person person = personService.getPerson(id);
        model.addAttribute("person", person);
        model.addAttribute("connections", personService.getConnections(person));
        return "person-connections";
    }
}
