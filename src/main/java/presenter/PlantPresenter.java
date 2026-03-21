package presenter;

import model.Plant;
import model.PlantService;
import model.PlantType;

import java.util.List;

public class PlantPresenter {
    private final PlantViewContract view;
    private final PlantService plantService;

    public PlantPresenter(PlantViewContract view, PlantService plantService) {
        this.view = view;
        this.plantService = plantService;
        this.view.setPlantPresenter(this);
    }

    public void initialize() {
        loadPlantTypes();
        loadPlants();
    }

    public void loadPlants() {
        view.displayPlants(plantService.getAllPlants());
    }

    public void loadPlantTypes() {
        view.displayPlantTypes(plantService.getPlantTypes());
    }

    public void addPlant(String name, String species, PlantType type, boolean carnivorous, String description, String imagePaths) {
        try {
            plantService.addPlant(name, species, type, carnivorous, description, imagePaths);
            view.showPlantMessage("Planta a fost adăugată.");
            view.clearPlantForm();
            loadPlants();
        } catch (IllegalArgumentException exception) {
            view.showPlantMessage(exception.getMessage());
        }
    }

    public void updatePlant(int id, String name, String species, PlantType type, boolean carnivorous, String description, String imagePaths) {
        try {
            plantService.updatePlant(id, name, species, type, carnivorous, description, imagePaths);
            view.showPlantMessage("Planta a fost actualizată.");
            view.clearPlantForm();
            loadPlants();
        } catch (IllegalArgumentException exception) {
            view.showPlantMessage(exception.getMessage());
        }
    }

    public void deletePlant(Plant plant) {
        if (plant == null) {
            view.showPlantMessage("Selectează o plantă.");
            return;
        }
        try {
            plantService.deletePlant(plant.getId());
            view.showPlantMessage("Planta a fost ștearsă.");
            view.clearPlantForm();
            loadPlants();
        } catch (IllegalArgumentException exception) {
            view.showPlantMessage(exception.getMessage());
        }
    }

    public void filterPlants(String typeName, String species, Boolean carnivorous) {
        List<Plant> result = plantService.filterPlants(typeName, species, carnivorous);
        view.displayPlants(result);
        view.showPlantMessage(result.isEmpty() ? "Nu există plante pentru filtrul selectat." : "Filtrarea a fost aplicată.");
    }

    public void clearFilters() {
        loadPlants();
        view.showPlantMessage("Filtrele au fost resetate.");
    }

    public void plantSelected(Plant plant) {
        if (plant == null) {
            view.clearPlantForm();
            return;
        }
        view.populatePlantForm(plant);
        String path = plant.getImages().isEmpty() ? "" : plant.getImages().get(0).getPath();
        view.showPlantImagePreview(path);
    }

    public void previewImage(String path) {
        view.showPlantImagePreview(path);
    }
}
