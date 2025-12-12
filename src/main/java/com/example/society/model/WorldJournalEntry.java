package com.example.society.model;

import com.example.society.model.Enums.LocationType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorldJournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime timestamp;

    @Column(length = 2048)
    private String text;

    /**
     * Место, где произошло событие мира.
     */
    @Enumerated(EnumType.STRING)
    private LocationType locationType;

    /**
     * Текстовое описание места.
     */
    private String locationDescription;
}
