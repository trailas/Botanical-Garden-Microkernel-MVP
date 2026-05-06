package model;

import java.util.ArrayList;
import java.util.List;

public class PlantService {
    private final PlantRepository plantRepository;
    private final PlantTypeRepository plantTypeRepository;

    public PlantService(PlantRepository plantRepository, PlantTypeRepository plantTypeRepository) {
        this.plantRepository = plantRepository;
        this.plantTypeRepository = plantTypeRepository;
    }

    public List<Plant> getAllPlants() {
        return plantRepository.findAll();
    }

    public List<Plant> filterPlants(String type, String species, Boolean carnivorous) {
        return plantRepository.filter(type, species, carnivorous);
    }

    public Plant addPlant(String name, String species, PlantType type, boolean carnivorous, String description, String imagePathsText) {
        validatePlant(name, species, type, null);
        Plant plant = new Plant(name.trim(), species.trim(), carnivorous, safeText(description), type);
        plant.setImages(parseImages(imagePathsText));
        return plantRepository.save(plant);
    }

    public void updatePlant(int id, String name, String species, PlantType type, boolean carnivorous, String description, String imagePathsText) {
        if (plantRepository.findById(id) == null) {
            throw new IllegalArgumentException("Planta selectată nu există.");
        }
        validatePlant(name, species, type, id);
        Plant plant = new Plant(id, name.trim(), species.trim(), carnivorous, safeText(description), type);
        plant.setImages(parseImages(imagePathsText));
        plantRepository.update(plant);
    }

    public void deletePlant(int id) {
        if (plantRepository.findById(id) == null) {
            throw new IllegalArgumentException("Planta selectată nu există.");
        }
        plantRepository.delete(id);
    }

    public List<PlantType> getPlantTypes() {
        return plantTypeRepository.findAll();
    }

    private void validatePlant(String name, String species, PlantType type, Integer excludeId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Denumirea plantei este obligatorie.");
        }
        if (species == null || species.isBlank()) {
            throw new IllegalArgumentException("Specia este obligatorie.");
        }
        if (type == null || plantTypeRepository.findById(type.getId()) == null) {
            throw new IllegalArgumentException("Tipul plantei este invalid.");
        }
        if (plantRepository.existsDuplicate(name, species, excludeId)) {
            throw new IllegalArgumentException("Există deja o plantă cu aceeași denumire și specie.");
        }
    }

    private List<PlantImage> parseImages(String imagePathsText) {
        List<PlantImage> images = new ArrayList<>();
        if (imagePathsText == null || imagePathsText.isBlank()) {
            return images;
        }
        String[] tokens = imagePathsText.split(",");
        for (String token : tokens) {
            String path = token.trim();
            if (!path.isBlank()) {
                images.add(new PlantImage(0, path));
            }
        }
        return images;
    }

    private String safeText(String text) {
        return text == null ? "" : text.trim();
    }
}
