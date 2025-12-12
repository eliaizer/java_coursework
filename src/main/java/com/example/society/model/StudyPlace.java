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
public class StudyPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String organizationName;

    private int quality;

    @ManyToOne
    private World world;

    @OneToMany(mappedBy = "studyPlace")
    @Builder.Default
    private List<Person> students = new ArrayList<>();
}
