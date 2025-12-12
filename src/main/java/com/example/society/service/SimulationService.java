package com.example.society.service;

import com.example.society.model.*;
import com.example.society.model.Enums.JournalEntryType;
import com.example.society.model.Enums.LocationType;
import com.example.society.model.Enums.WeatherCondition;
import com.example.society.model.Enums.SocialConnectionType;
import com.example.society.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SimulationService {

    private final WorldRepository worldRepository;
    private final WeatherRepository weatherRepository;
    private final CityInfrastructureRepository cityInfrastructureRepository;
    private final CityTransportRepository cityTransportRepository;
    private final PersonRepository personRepository;
    private final SocialConnectionRepository socialConnectionRepository;
    private final PersonJournalRepository personJournalRepository;
    private final WorldJournalRepository worldJournalRepository;

    private final Random random = new Random();

    @Transactional
    public void simulateStep(Long worldId) {
        World world = worldRepository.findById(worldId)
                .orElseThrow(() -> new IllegalArgumentException("World not found"));

        Weather weather = weatherRepository.findFirstByWorldAndCurrentWeatherTrue(world)
                .orElseGet(() -> createDefaultWeather(world));

        // Продвигаем время симуляции
        weather.setSimulationTime(
                weather.getSimulationTime() == null
                        ? LocalDateTime.now()
                        : weather.getSimulationTime().plusMinutes(30)
        );
        randomizeWeather(weather);
        weatherRepository.save(weather);

        // Берём только людей этого мира
        List<Person> people = personRepository.findByWorld(world);

        // 1) Обновляем места, где находятся люди (дом/учёба/работа/улица/транспорт)
        updateLocations(world, people, weather);

        // 2) Группируем людей по местам для соц. взаимодействий
        Map<Long, List<Person>> locationGroups = groupPersonsByLocation(people);

        // 3) Обновляем настроение и мысли
        for (Person person : people) {
            updateMoodFromEnvironment(person, world, weather);
            personRepository.save(person);
            logMoodThoughtIfNeeded(person, weather);
        }

        // 4) Социальные взаимодействия внутри групп
        for (List<Person> group : locationGroups.values()) {
            simulateSocialInteractionsInGroup(group);
        }
    }

    private Weather createDefaultWeather(World world) {
        Weather w = Weather.builder()
                .world(world)
                .condition(WeatherCondition.SUNNY)
                .temperature(20)
                .windSpeed(2)
                .pressure(760)
                .daylightHours(12)
                .illumination(1.0)
                .simulationTime(LocalDateTime.now())
                .currentWeather(true)
                .build();
        return weatherRepository.save(w);
    }

    private void randomizeWeather(Weather w) {
        w.setTemperature(w.getTemperature() + (random.nextDouble() * 4 - 2));
        w.setWindSpeed(Math.max(0, w.getWindSpeed() + (random.nextDouble() * 2 - 1)));

        if (random.nextDouble() < 0.1) {
            WeatherCondition[] values = WeatherCondition.values();
            w.setCondition(values[random.nextInt(values.length)]);
        }

        if (w.getSimulationTime() != null) {
            int hour = w.getSimulationTime().getHour();
            if (hour >= 6 && hour <= 22) {
                w.setIllumination(1.0);
            } else {
                w.setIllumination(0.2);
            }
        } else {
            w.setIllumination(1.0);
        }
    }

    /**
     * Обновляем locationType людей: вероятность пересечения зависит от их прикреплённых мест.
     */
    private void updateLocations(World world, List<Person> people, Weather weather) {
        int hour = 12;
        if (weather != null && weather.getSimulationTime() != null) {
            hour = weather.getSimulationTime().getHour();
        }

        for (Person p : people) {
            updateLocationForPerson(p, hour);
        }
    }

    private void updateLocationForPerson(Person p, int hour) {
        double r = random.nextDouble();

        // Учёба приоритетна утром
        if (p.getStudyPlace() != null && hour >= 8 && hour <= 15) {
            if (r < 0.1) {
                p.setCurrentLocationType(LocationType.TRANSPORT);
            } else if (r < 0.9) {
                p.setCurrentLocationType(LocationType.STUDY);
            } else {
                p.setCurrentLocationType(LocationType.HOME);
            }
            return;
        }

        // Работа днём
        if (p.getWorkPlace() != null && hour >= 9 && hour <= 18) {
            if (r < 0.1) {
                p.setCurrentLocationType(LocationType.TRANSPORT);
            } else if (r < 0.9) {
                p.setCurrentLocationType(LocationType.WORK);
            } else {
                p.setCurrentLocationType(LocationType.HOME);
            }
            return;
        }

        // Остальное время: в основном дома, иногда на улице или в транспорте
        if (r < 0.6) {
            p.setCurrentLocationType(LocationType.HOME);
        } else if (r < 0.85) {
            p.setCurrentLocationType(LocationType.STREET);
        } else {
            p.setCurrentLocationType(LocationType.TRANSPORT);
        }
    }

    private Map<Long, List<Person>> groupPersonsByLocation(List<Person> people) {
        Map<Long, List<Person>> groups = new HashMap<>();
        for (Person p : people) {
            long key = computeLocationKey(p);
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(p);
        }
        return groups;
    }

    /**
     * Ключ для группировки: тип локации + id дома/работы/учёбы.
     */
    private long computeLocationKey(Person p) {
        LocationType type = p.getCurrentLocationType();
        if (type == null) return -1;
        long base = type.ordinal() * 1_000_000L;
        Long id = null;
        switch (type) {
            case HOME -> id = (p.getHome() != null ? p.getHome().getId() : null);
            case WORK -> id = (p.getWorkPlace() != null ? p.getWorkPlace().getId() : null);
            case STUDY -> id = (p.getStudyPlace() != null ? p.getStudyPlace().getId() : null);
            case STREET, TRANSPORT -> id = null;
            default -> id = null;
        }
        return (id == null ? base : base + id);
    }

    private void updateMoodFromEnvironment(Person person, World world, Weather weather) {
        int mood = person.getMood();

        int quality = 5;
        if (person.getCurrentLocationType() == LocationType.HOME && person.getHome() != null) {
            quality = person.getHome().getQuality();
        } else if (person.getCurrentLocationType() == LocationType.WORK && person.getWorkPlace() != null) {
            quality = person.getWorkPlace().getQuality();
        } else if (person.getCurrentLocationType() == LocationType.STUDY && person.getStudyPlace() != null) {
            quality = person.getStudyPlace().getQuality();
        } else if (person.getCurrentLocationType() == LocationType.STREET) {
            quality = cityInfrastructureRepository.findByWorld(world)
                    .map(CityInfrastructure::getQuality).orElse(5);
        } else if (person.getCurrentLocationType() == LocationType.TRANSPORT) {
            quality = cityTransportRepository.findByWorld(world)
                    .map(CityTransport::getQuality).orElse(5);
        }

        int deltaFromQuality = quality - 5;
        mood += deltaFromQuality;

        if (person.isLikesHome() && person.getCurrentLocationType() == LocationType.HOME) {
            mood += 5;
        }
        if (person.isDislikesHome() && person.getCurrentLocationType() == LocationType.HOME) {
            mood -= 5;
        }

        if (weather != null) {
            WeatherCondition cond = weather.getCondition();
            if (cond == WeatherCondition.SUNNY) {
                if (person.isLikesSun()) mood += 4;
                if (person.isDislikesSun()) mood -= 4;
            } else if (cond == WeatherCondition.CLOUDY) {
                if (person.isLikesCloudy()) mood += 2;
                if (person.isDislikesCloudy()) mood -= 2;
            } else if (cond == WeatherCondition.RAIN || cond == WeatherCondition.STORM) {
                if (person.isLikesRain()) mood += 2;
                if (person.isDislikesRain()) mood -= 6;
            }

            if (weather.getWindSpeed() > 5) {
                if (person.isLikesWind()) mood += 2;
                if (person.isDislikesWind()) mood -= 2;
            }
        }

        if (mood > 50) mood -= 1;
        else if (mood < 50) mood += 1;

        if (mood < 0) mood = 0;
        if (mood > 100) mood = 100;

        person.setMood(mood);
    }

    private void logMoodThoughtIfNeeded(Person person, Weather weather) {
        if (random.nextDouble() >= 0.2) {
            return;
        }

        LocationType locType = person.getCurrentLocationType();
        String locDesc = buildLocationDescription(person);

        String text;

        // Специальные мысли с привязкой к месту и погоде
        if (weather != null &&
                (weather.getCondition() == WeatherCondition.RAIN || weather.getCondition() == WeatherCondition.STORM) &&
                person.isDislikesRain()) {

            String placePhrase = placePhraseForSentence(locType);

            text = "Идёт дождь, поэтому я грустный " + placePhrase + ". Настроение " + person.getMood();
        } else if (weather != null &&
                weather.getCondition() == WeatherCondition.SUNNY &&
                person.isLikesSun()) {

            String placePhrase = placePhraseForSentence(locType);

            text = "Солнечно, и мне это нравится " + placePhrase + ". Настроение " + person.getMood();
        } else {
            // Общие мысли
            if (person.getMood() < 30) {
                text = "Мне грустно. Настроение " + person.getMood();
            } else if (person.getMood() > 70) {
                text = "Я чувствую себя отлично! Настроение " + person.getMood();
            } else {
                text = "Обычный день. Настроение " + person.getMood();
            }
        }

        savePersonJournal(person, JournalEntryType.THOUGHT, text, locType, locDesc);
    }

    private String buildLocationDescription(Person person) {
        LocationType type = person.getCurrentLocationType();
        if (type == null) {
            return "неизвестное место";
        }
        return switch (type) {
            case HOME -> {
                if (person.getHome() != null && person.getHome().getAddress() != null) {
                    yield "дом (" + person.getHome().getAddress() + ")";
                }
                yield "дом";
            }
            case WORK -> {
                if (person.getWorkPlace() != null && person.getWorkPlace().getName() != null) {
                    yield "работа (" + person.getWorkPlace().getName() + ")";
                }
                yield "работа";
            }
            case STUDY -> {
                if (person.getStudyPlace() != null && person.getStudyPlace().getName() != null) {
                    yield "учёба (" + person.getStudyPlace().getName() + ")";
                }
                yield "учёба";
            }
            case TRANSPORT -> "городской транспорт";
            case STREET -> "улица города";
        };
    }

    private void simulateSocialInteractionsInGroup(List<Person> group) {
        if (group.size() < 2) return;

        for (int i = 0; i < group.size(); i++) {
            Person a = group.get(i);
            for (int j = i + 1; j < group.size(); j++) {
                Person b = group.get(j);

                double probability = computeInteractionProbability(a);
                if (random.nextDouble() < probability) {
                    performInteraction(a, b);
                }
            }
        }
    }

    private double computeInteractionProbability(Person person) {
        double base;
        LocationType type = person.getCurrentLocationType();
        if (type == null) return 0.0;
        switch (type) {
            case STREET -> base = 0.05;
            case TRANSPORT -> base = 0.10;
            case STUDY -> base = 0.25;
            case WORK -> base = 0.50;
            case HOME -> base = 1.00;
            default -> base = 0.05;
        }

        double socialFactor = 0.3 + 0.7 * (person.getSocialLevel() / 100.0);
        double moodFactor = 0.3 + 0.7 * (person.getMood() / 100.0);

        double probability = base * socialFactor * moodFactor;

        return Math.min(probability, 1.0);
    }

    /**
     * Проверяем, знакомы ли люди: есть ли уже социальная связь в любом направлении.
     */
    private boolean alreadyAcquainted(Person a, Person b) {
        List<SocialConnection> fromA = socialConnectionRepository.findByFromPerson(a);
        for (SocialConnection c : fromA) {
            if (c.getToPerson().getId().equals(b.getId())) {
                return true;
            }
        }
        List<SocialConnection> fromB = socialConnectionRepository.findByFromPerson(b);
        for (SocialConnection c : fromB) {
            if (c.getToPerson().getId().equals(a.getId())) {
                return true;
            }
        }
        return false;
    }

    private void performInteraction(Person a, Person b) {
        int quality = random.nextInt(101);

        LocationType locType = a.getCurrentLocationType();
        String locDesc = buildLocationDescription(a);
        String placePhrase = placePhraseForSentence(locType);

        if (quality < 50) {
            // Неудачное общение
            adjustMood(a, -5);
            adjustMood(b, -5);

            savePersonJournal(a, JournalEntryType.EVENT,
                    "Неудачное общение с " + b.getName() + " " + placePhrase + ".", locType, locDesc);
            savePersonJournal(b, JournalEntryType.EVENT,
                    "Неудачное общение с " + a.getName() + " " + placePhrase + ".", locType, locDesc);

            saveWorldEvent(a.getName() + " и " + b.getName() + " неловко пообщались " + placePhrase + ".",
                    locType, locDesc);
        } else {
            boolean acquainted = alreadyAcquainted(a, b);

            if (!acquainted) {
                // Первое знакомство — только один раз
                adjustMood(a, +5);
                adjustMood(b, +5);

                ensureSocialConnection(a, b);
                ensureSocialConnection(b, a);

                savePersonJournal(a, JournalEntryType.EVENT,
                        "Я познакомился с " + b.getName() + " " + placePhrase + ".", locType, locDesc);
                savePersonJournal(b, JournalEntryType.EVENT,
                        "Я познакомился с " + a.getName() + " " + placePhrase + ".", locType, locDesc);

                saveWorldEvent(a.getName() + " познакомился с " + b.getName() + " " + placePhrase + ".",
                        locType, locDesc);
            } else {
                // Уже знакомы: просто общение, без повторного "знакомства"
                adjustMood(a, +2);
                adjustMood(b, +2);

                strengthenSocialConnection(a, b);
                strengthenSocialConnection(b, a);

                savePersonJournal(a, JournalEntryType.EVENT,
                        "Я пообщался с " + b.getName() + " " + placePhrase + ".", locType, locDesc);
                savePersonJournal(b, JournalEntryType.EVENT,
                        "Я пообщался с " + a.getName() + " " + placePhrase + ".", locType, locDesc);

                saveWorldEvent(a.getName() + " и " + b.getName() + " пообщались " + placePhrase + ".",
                        locType, locDesc);
            }
        }
    }

    private String placePhraseForSentence(LocationType locType) {
        LocationType type = (locType != null ? locType : LocationType.STREET);
        return switch (type) {
            case HOME -> "дома";
            case WORK -> "на работе";
            case STUDY -> "на учёбе";
            case TRANSPORT -> "в транспорте";
            case STREET -> "на улице";
        };
    }

    private void adjustMood(Person p, int delta) {
        int mood = p.getMood() + delta;
        if (mood < 0) mood = 0;
        if (mood > 100) mood = 100;
        p.setMood(mood);
        personRepository.save(p);
    }

    /**
     * Создаём связь между людьми, если её ещё нет.
     */
    private void ensureSocialConnection(Person from, Person to) {
        List<SocialConnection> existing = socialConnectionRepository.findByFromPerson(from);
        for (SocialConnection c : existing) {
            if (c.getToPerson().getId().equals(to.getId())) {
                // Уже есть связь — ничего не делаем
                return;
            }
        }

        SocialConnection c = SocialConnection.builder()
                .fromPerson(from)
                .toPerson(to)
                .type(SocialConnectionType.ACQUAINTANCE)
                .closeness(30)
                .build();
        socialConnectionRepository.save(c);
    }

    /**
     * Усиливаем уже существующую связь при повторных общениях.
     */
    private void strengthenSocialConnection(Person from, Person to) {
        List<SocialConnection> existing = socialConnectionRepository.findByFromPerson(from);
        for (SocialConnection c : existing) {
            if (c.getToPerson().getId().equals(to.getId())) {
                c.setCloseness(Math.min(100, c.getCloseness() + 5));
                socialConnectionRepository.save(c);
                return;
            }
        }
    }

    private void savePersonJournal(Person p, JournalEntryType type, String text,
                                   LocationType locType, String locDesc) {
        PersonJournalEntry entry = PersonJournalEntry.builder()
                .person(p)
                .timestamp(LocalDateTime.now())
                .type(type)
                .text(text)
                .locationType(locType)
                .locationDescription(locDesc)
                .build();
        personJournalRepository.save(entry);
    }

    private void saveWorldEvent(String text, LocationType locType, String locDesc) {
        WorldJournalEntry entry = WorldJournalEntry.builder()
                .timestamp(LocalDateTime.now())
                .text(text)
                .locationType(locType)
                .locationDescription(locDesc)
                .build();
        worldJournalRepository.save(entry);
    }
}
