package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlantInstanceRepository {

    public PlantInstance save(PlantInstance instance) {
        String sql = "INSERT INTO plant_instance(plant_id, zone_id, age, height_cm, health_status, image_path) VALUES(?,?,?,?,?,?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, instance.getPlant().getId());
            statement.setInt(2, instance.getZone().getId());
            statement.setInt(3, instance.getAge());
            statement.setDouble(4, instance.getHeightCm());
            statement.setString(5, instance.getHealthStatus());
            statement.setString(6, instance.getImagePath());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    instance.setId(keys.getInt(1));
                }
            }
            return instance;
        } catch (SQLException exception) {
            throw new RuntimeException("Could not save plant instance", exception);
        }
    }

    public void update(PlantInstance instance) {
        String sql = "UPDATE plant_instance SET plant_id=?, zone_id=?, age=?, height_cm=?, health_status=?, image_path=? WHERE instance_id=?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, instance.getPlant().getId());
            statement.setInt(2, instance.getZone().getId());
            statement.setInt(3, instance.getAge());
            statement.setDouble(4, instance.getHeightCm());
            statement.setString(5, instance.getHealthStatus());
            statement.setString(6, instance.getImagePath());
            statement.setInt(7, instance.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Could not update plant instance", exception);
        }
    }

    public void delete(int instanceId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM plant_instance WHERE instance_id=?")) {
            statement.setInt(1, instanceId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Could not delete plant instance", exception);
        }
    }

    public List<PlantInstance> findAll() {
        String sql = baseQuery() + " ORDER BY z.zone_name, p.species, p.name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapInstances(resultSet);
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load plant instances", exception);
        }
    }

    public PlantInstance findById(int id) {
        String sql = baseQuery() + " WHERE i.instance_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<PlantInstance> instances = mapInstances(resultSet);
                return instances.isEmpty() ? null : instances.get(0);
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load plant instance by id", exception);
        }
    }

    public List<PlantInstance> findBySpecies(String species) {
        String sql = baseQuery() + " WHERE lower(p.species) LIKE lower(?) ORDER BY z.zone_name, p.name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + species.trim() + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapInstances(resultSet);
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not search instances by species", exception);
        }
    }

    private String baseQuery() {
        return """
                SELECT i.instance_id, i.age, i.height_cm, i.health_status, i.image_path,
                       p.plant_id, p.name, p.species, p.is_carnivorous, p.description,
                       t.type_id, t.type_name,
                       z.zone_id, z.zone_name, z.description AS zone_description
                FROM plant_instance i
                JOIN plant p ON i.plant_id = p.plant_id
                JOIN plant_type t ON p.type_id = t.type_id
                JOIN zone z ON i.zone_id = z.zone_id
                """;
    }

    private List<PlantInstance> mapInstances(ResultSet resultSet) throws SQLException {
        List<PlantInstance> instances = new ArrayList<>();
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
            Zone zone = new Zone(
                    resultSet.getInt("zone_id"),
                    resultSet.getString("zone_name"),
                    resultSet.getString("zone_description")
            );
            PlantInstance instance = new PlantInstance(
                    resultSet.getInt("instance_id"),
                    plant,
                    zone,
                    resultSet.getInt("age"),
                    resultSet.getDouble("height_cm"),
                    resultSet.getString("health_status"),
                    resultSet.getString("image_path")
            );
            instances.add(instance);
        }
        return instances;
    }
}
