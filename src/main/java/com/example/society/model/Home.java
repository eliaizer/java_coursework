package com.example.society.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Home {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String address;

    private int quality;

    @ManyToOne
    private World world;

    @OneToMany(mappedBy = "home")
    @Builder.Default
    private List<Person> residents = new ArrayList<>();
}
