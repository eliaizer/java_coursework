package com.example.society.model;

import com.example.society.model.Enums.LocationType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int age;

    /** Настроение 0..100 */
    private int mood;

    /** Социальность (0..100) */
    private int socialLevel;

    /** Предпочтения: любит/не любит дом */
    private boolean likesHome;
    private boolean dislikesHome;

    /** Предпочтения по солнцу */
    private boolean likesSun;
    private boolean dislikesSun;

    /** Предпочтения по дождю */
    private boolean likesRain;
    private boolean dislikesRain;

    /** Предпочтения по пасмурной погоде */
    private boolean likesCloudy;
    private boolean dislikesCloudy;

    /** Предпочтения по ветру */
    private boolean likesWind;
    private boolean dislikesWind;

    @ManyToOne
    private Home home;

    @ManyToOne
    private StudyPlace studyPlace;

    @ManyToOne
    private WorkPlace workPlace;

    @ManyToOne
    private World world;

    @Enumerated(EnumType.STRING)
    private LocationType currentLocationType;
}
