package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlantRepository {

    public Plant save(Plant plant) {
        String sql = "INSERT INTO plant(name, species, type_id, is_carnivorous, description) VALUES(?,?,?,?,?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, plant.getName());
            statement.setString(2, plant.getSpecies());
            statement.setInt(3, plant.getType().getId());
            statement.setInt(4, plant.isCarnivorous() ? 1 : 0);
            statement.setString(5, plant.getDescription());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    plant.setId(keys.getInt(1));
                }
            }

            saveImages(connection, plant);
            return plant;
        } catch (SQLException exception) {
            throw new RuntimeException("Could not save plant", exception);
        }
    }

    public void update(Plant plant) {
        String sql = "UPDATE plant SET name=?, species=?, type_id=?, is_carnivorous=?, description=? WHERE plant_id=?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, plant.getName());
            statement.setString(2, plant.getSpecies());
            statement.setInt(3, plant.getType().getId());
            statement.setInt(4, plant.isCarnivorous() ? 1 : 0);
            statement.setString(5, plant.getDescription());
            statement.setInt(6, plant.getId());
            statement.executeUpdate();

            deleteImages(connection, plant.getId());
            saveImages(connection, plant);
        } catch (SQLException exception) {
            throw new RuntimeException("Could not update plant", exception);
        }
    }

    public void delete(int plantId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM plant WHERE plant_id=?")) {
            statement.setInt(1, plantId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Could not delete plant", exception);
        }
    }

    public List<Plant> findAll() {
        String sql = """
                SELECT p.plant_id, p.name, p.species, p.is_carnivorous, p.description,
                       t.type_id, t.type_name
                FROM plant p
                JOIN plant_type t ON p.type_id = t.type_id
                ORDER BY t.type_name, p.species, p.name
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            List<Plant> plants = new ArrayList<>();
            Map<Integer, List<PlantImage>> imagesByPlant = loadImages(connection);
            while (resultSet.next()) {
                PlantType type = new PlantType(resultSet.getInt("type_id"), resultSet.getString("type_name"));
                Plant plant = new Plant(
                        resultSet.getInt("plant_id"),
                        resultSet.getString("name"),
                        resultSet.getString("species"),
                        resultSet.getInt("is_carnivorous") == 1,
                        resultSet.getString("description"),
                        type
                );
                plant.setImages(imagesByPlant.getOrDefault(plant.getId(), new ArrayList<>()));
                plants.add(plant);
            }
            return plants;
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load plants", exception);
        }
    }

    public Plant findById(int id) {
        String sql = """
                SELECT p.plant_id, p.name, p.species, p.is_carnivorous, p.description,
                       t.type_id, t.type_name
                FROM plant p
                JOIN plant_type t ON p.type_id = t.type_id
                WHERE p.plant_id = ?
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Plant plant = new Plant(
                            resultSet.getInt("plant_id"),
                            resultSet.getString("name"),
                            resultSet.getString("species"),
                            resultSet.getInt("is_carnivorous") == 1,
                            resultSet.getString("description"),
                            new PlantType(resultSet.getInt("type_id"), resultSet.getString("type_name"))
                    );
                    plant.setImages(loadImagesForPlant(connection, plant.getId()));
                    return plant;
                }
                return null;
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load plant by id", exception);
        }
    }

    public boolean existsDuplicate(String name, String species, Integer excludeId) {
        String sql = "SELECT COUNT(*) FROM plant WHERE lower(name)=lower(?) AND lower(species)=lower(?) AND (? IS NULL OR plant_id <> ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, species.trim());
            if (excludeId == null) {
                statement.setNull(3, java.sql.Types.INTEGER);
                statement.setNull(4, java.sql.Types.INTEGER);
            } else {
                statement.setInt(3, excludeId);
                statement.setInt(4, excludeId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not check plant duplicate", exception);
        }
    }

    public List<Plant> filter(String typeName, String species, Boolean carnivorous) {
        StringBuilder sql = new StringBuilder("""
                SELECT p.plant_id, p.name, p.species, p.is_carnivorous, p.description,
                       t.type_id, t.type_name
                FROM plant p
                JOIN plant_type t ON p.type_id = t.type_id
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();

        if (typeName != null && !typeName.isBlank()) {
            sql.append(" AND lower(t.type_name)=lower(?) ");
            params.add(typeName.trim());
        }
        if (species != null && !species.isBlank()) {
            sql.append(" AND lower(p.species) LIKE lower(?) ");
            params.add("%" + species.trim() + "%");
        }
        if (carnivorous != null) {
            sql.append(" AND p.is_carnivorous=? ");
            params.add(carnivorous ? 1 : 0);
        }
        sql.append(" ORDER BY t.type_name, p.species, p.name ");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                Map<Integer, List<PlantImage>> imagesByPlant = loadImages(connection);
                List<Plant> plants = new ArrayList<>();
                while (resultSet.next()) {
                    Plant plant = new Plant(
                            resultSet.getInt("plant_id"),
                            resultSet.getString("name"),
                            resultSet.getString("species"),
                            resultSet.getInt("is_carnivorous") == 1,
                            resultSet.getString("description"),
                            new PlantType(resultSet.getInt("type_id"), resultSet.getString("type_name"))
                    );
                    plant.setImages(imagesByPlant.getOrDefault(plant.getId(), new ArrayList<>()));
                    plants.add(plant);
                }
                return plants;
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not filter plants", exception);
        }
    }

    private void saveImages(Connection connection, Plant plant) throws SQLException {
        if (plant.getImages() == null || plant.getImages().isEmpty()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO plant_image(plant_id, image_path) VALUES(?,?)")) {
            for (PlantImage image : plant.getImages()) {
                statement.setInt(1, plant.getId());
                statement.setString(2, image.getPath());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void deleteImages(Connection connection, int plantId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM plant_image WHERE plant_id=?")) {
            statement.setInt(1, plantId);
            statement.executeUpdate();
        }
    }

    private Map<Integer, List<PlantImage>> loadImages(Connection connection) throws SQLException {
        Map<Integer, List<PlantImage>> result = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT image_id, plant_id, image_path FROM plant_image");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                PlantImage image = new PlantImage(
                        resultSet.getInt("image_id"),
                        resultSet.getInt("plant_id"),
                        resultSet.getString("image_path")
                );
                result.computeIfAbsent(image.getPlantId(), key -> new ArrayList<>()).add(image);
            }
        }
        return result;
    }

    private List<PlantImage> loadImagesForPlant(Connection connection, int plantId) throws SQLException {
        List<PlantImage> images = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT image_id, plant_id, image_path FROM plant_image WHERE plant_id=?")) {
            statement.setInt(1, plantId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    images.add(new PlantImage(
                            resultSet.getInt("image_id"),
                            resultSet.getInt("plant_id"),
                            resultSet.getString("image_path")
                    ));
                }
            }
        }
        return images;
    }
}
