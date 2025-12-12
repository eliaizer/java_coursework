INSERT INTO world (id, name, relief, climate_zone, has_water_bodies, has_forest)
VALUES (1, 'По умолчанию', 'PLAIN', 'TEMPERATE', true, true)
ON CONFLICT DO NOTHING;
