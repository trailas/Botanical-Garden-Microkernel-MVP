package model;

import java.util.List;

public class PlantInstanceService {
    private final PlantInstanceRepository plantInstanceRepository;
    private final PlantRepository plantRepository;
    private final ZoneRepository zoneRepository;

    public PlantInstanceService(PlantInstanceRepository plantInstanceRepository,
                                PlantRepository plantRepository,
                                ZoneRepository zoneRepository) {
        this.plantInstanceRepository = plantInstanceRepository;
        this.plantRepository = plantRepository;
        this.zoneRepository = zoneRepository;
    }

    public List<PlantInstance> getAllInstances() {
        return plantInstanceRepository.findAll();
    }

    public List<PlantInstance> searchBySpecies(String species) {
        if (species == null || species.isBlank()) {
            throw new IllegalArgumentException("Specia este obligatorie pentru căutare.");
        }
        return plantInstanceRepository.findBySpecies(species.trim());
    }

    public PlantInstance addInstance(Plant plant, Zone zone, int age, double heightCm, String healthStatus, String imagePath) {
        validateInstance(plant, zone, age, heightCm, healthStatus, null);
        PlantInstance instance = new PlantInstance(plant, zone, age, heightCm, healthStatus.trim(), safeText(imagePath));
        return plantInstanceRepository.save(instance);
    }

    public void updateInstance(int id, Plant plant, Zone zone, int age, double heightCm, String healthStatus, String imagePath) {
        if (plantInstanceRepository.findById(id) == null) {
            throw new IllegalArgumentException("Exemplarul selectat nu există.");
        }
        validateInstance(plant, zone, age, heightCm, healthStatus, id);
        PlantInstance instance = new PlantInstance(id, plant, zone, age, heightCm, healthStatus.trim(), safeText(imagePath));
        plantInstanceRepository.update(instance);
    }

    public void deleteInstance(int id) {
        if (plantInstanceRepository.findById(id) == null) {
            throw new IllegalArgumentException("Exemplarul selectat nu există.");
        }
        plantInstanceRepository.delete(id);
    }

    public List<Zone> getZones() {
        return zoneRepository.findAll();
    }

    private void validateInstance(Plant plant, Zone zone, int age, double heightCm, String healthStatus, Integer excludeId) {
        if (plant == null || plantRepository.findById(plant.getId()) == null) {
            throw new IllegalArgumentException("Planta selectată este invalidă.");
        }
        if (zone == null || zoneRepository.findById(zone.getId()) == null) {
            throw new IllegalArgumentException("Zona selectată este invalidă.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Vârsta nu poate fi negativă.");
        }
        if (heightCm < 0) {
            throw new IllegalArgumentException("Înălțimea nu poate fi negativă.");
        }
        if (healthStatus == null || healthStatus.isBlank()) {
            throw new IllegalArgumentException("Starea de sănătate este obligatorie.");
        }
    }

    private String safeText(String text) {
        return text == null ? "" : text.trim();
    }
}
