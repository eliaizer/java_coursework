package com.example.society.model;

import com.example.society.model.Enums.SocialConnectionType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Person fromPerson;

    @ManyToOne
    private Person toPerson;

    @Enumerated(EnumType.STRING)
    private SocialConnectionType type;

    private int closeness;
}
