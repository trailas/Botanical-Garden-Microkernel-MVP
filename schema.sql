PRAGMA foreign_keys = ON;

CREATE TABLE plant_type (
    type_id INTEGER PRIMARY KEY AUTOINCREMENT,
    type_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE zone (
    zone_id INTEGER PRIMARY KEY AUTOINCREMENT,
    zone_name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

CREATE TABLE plant (
    plant_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(150) NOT NULL,
    species VARCHAR(150) NOT NULL,
    type_id INTEGER NOT NULL,
    is_carnivorous BOOLEAN NOT NULL,
    description TEXT,
    UNIQUE(name, species),
    FOREIGN KEY (type_id) REFERENCES plant_type(type_id)
);

CREATE TABLE plant_image (
    image_id INTEGER PRIMARY KEY AUTOINCREMENT,
    plant_id INTEGER NOT NULL,
    image_path VARCHAR(500) NOT NULL,
    FOREIGN KEY (plant_id) REFERENCES plant(plant_id) ON DELETE CASCADE
);

CREATE TABLE plant_instance (
    instance_id INTEGER PRIMARY KEY AUTOINCREMENT,
    plant_id INTEGER NOT NULL,
    zone_id INTEGER NOT NULL,
    age INTEGER NOT NULL,
    height_cm FLOAT NOT NULL,
    health_status VARCHAR(100) NOT NULL,
    image_path VARCHAR(500),
    FOREIGN KEY (plant_id) REFERENCES plant(plant_id) ON DELETE CASCADE,
    FOREIGN KEY (zone_id) REFERENCES zone(zone_id)
);
