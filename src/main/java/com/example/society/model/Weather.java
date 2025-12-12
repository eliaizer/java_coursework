package com.example.society.model;

import com.example.society.model.Enums.WeatherCondition;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Weather {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private World world;

    @Enumerated(EnumType.STRING)
    private WeatherCondition condition;

    private double temperature;
    private double windSpeed;
    private double pressure;

    private int daylightHours;

    private LocalDateTime simulationTime;

    private double illumination;

    private boolean currentWeather;
}
