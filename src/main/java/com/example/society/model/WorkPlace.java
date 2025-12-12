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
public class WorkPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String organizationName;

    private int quality;

    @ManyToOne
    private World world;

    @OneToMany(mappedBy = "workPlace")
    @Builder.Default
    private List<Person> employees = new ArrayList<>();
}
