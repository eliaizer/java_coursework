package com.example.society.model;

import com.example.society.model.Enums.JournalEntryType;
import com.example.society.model.Enums.LocationType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonJournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Person person;

    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    private JournalEntryType type;

    @Column(length = 1024)
    private String text;

    /**
     * Где произошла мысль или событие.
     */
    @Enumerated(EnumType.STRING)
    private LocationType locationType;

    /**
     * Человекочитаемое описание места (например, "дома", "в транспорте", "на улице города").
     */
    private String locationDescription;
}
