package com.example.society.model;

import com.example.society.model.Enums.ClimateZone;
import com.example.society.model.Enums.ReliefType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class World {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private ReliefType relief;

    @Enumerated(EnumType.STRING)
    private ClimateZone climateZone;

    private boolean hasWaterBodies;
    private boolean hasForest;
}
