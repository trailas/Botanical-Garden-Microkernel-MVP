package presenter;

import model.Plant;
import model.PlantService;
import model.PlantType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlantPresenter {
    private final PlantViewContract view;
    private final PlantService plantService;
    private final Runnable plantsChangedNotifier;

    public PlantPresenter(PlantViewContract view, PlantService plantService, Runnable plantsChangedNotifier) {
        this.view = view;
        this.plantService = plantService;
        this.plantsChangedNotifier = plantsChangedNotifier;
        this.view.setPlantPresenter(this);
    }

    public void initialize() {
        loadPlantTypes();
        loadPlants();
    }

    public void loadPlants() {
        view.displayPlants(toPlantRows(plantService.getAllPlants()));
    }

    public void loadPlantTypes() {
        List<String> typeNames = new ArrayList<>();
        for (PlantType type : plantService.getPlantTypes()) {
            typeNames.add(type.getName());
        }
        view.displayPlantTypes(typeNames);
    }

    public void addPlant(String name, String species, String typeName, boolean carnivorous, String description, String imagePaths) {
        try {
            PlantType type = findPlantTypeByName(typeName);
            plantService.addPlant(name, species, type, carnivorous, description, imagePaths);
            view.showPlantMessage("Planta a fost adaugata.");
            view.clearPlantForm();
            loadPlants();
            notifyPlantsChanged();
        } catch (IllegalArgumentException exception) {
            view.showPlantMessage(exception.getMessage());
        }
    }

    public void updatePlant(String idText, String name, String species, String typeName, boolean carnivorous, String description, String imagePaths) {
        try {
            int id = parseId(idText, "Planta selectata este invalida.");
            PlantType type = findPlantTypeByName(typeName);
            plantService.updatePlant(id, name, species, type, carnivorous, description, imagePaths);
            view.showPlantMessage("Planta a fost actualizata.");
            view.clearPlantForm();
            loadPlants();
            notifyPlantsChanged();
        } catch (IllegalArgumentException exception) {
            view.showPlantMessage(exception.getMessage());
        }
    }

    public void deletePlant(String idText) {
        if (idText == null || idText.isBlank()) {
            view.showPlantMessage("Selecteaza o planta.");
            return;
        }
        try {
            int id = parseId(idText, "Planta selectata este invalida.");
            plantService.deletePlant(id);
            view.showPlantMessage("Planta a fost stearsa.");
            view.clearPlantForm();
            loadPlants();
            notifyPlantsChanged();
        } catch (IllegalArgumentException exception) {
            view.showPlantMessage(exception.getMessage());
        }
    }

    public void filterPlants(String typeName, String species, Boolean carnivorous) {
        String safeType = (typeName == null || typeName.isBlank()) ? null : typeName;
        List<Plant> result = plantService.filterPlants(safeType, species, carnivorous);
        view.displayPlants(toPlantRows(result));
        view.showPlantMessage(result.isEmpty() ? "Nu exista plante pentru filtrul selectat." : "Filtrarea a fost aplicata.");
    }

    public void clearFilters() {
        loadPlants();
        view.showPlantMessage("Filtrele au fost resetate.");
    }

    public void plantSelected(Map<String, String> plantRow) {
        if (plantRow == null) {
            view.clearPlantForm();
            return;
        }
        view.populatePlantForm(plantRow);
        view.showPlantImagePreview(extractFirstImagePath(plantRow.get("images")));
    }

    public void previewImage(String path) {
        view.showPlantImagePreview(extractFirstImagePath(path));
    }

    private List<Map<String, String>> toPlantRows(List<Plant> plants) {
        List<Map<String, String>> rows = new ArrayList<>();
        for (Plant plant : plants) {
            Map<String, String> row = new HashMap<>();
            row.put("id", String.valueOf(plant.getId()));
            row.put("name", safe(plant.getName()));
            row.put("species", safe(plant.getSpecies()));
            row.put("type", plant.getType() == null ? "" : safe(plant.getType().getName()));
            row.put("carnivorous", plant.isCarnivorous() ? "Da" : "Nu");
            row.put("description", safe(plant.getDescription()));
            row.put("images", safe(plant.getImagePathsAsText()));
            rows.add(row);
        }
        return rows;
    }

    private PlantType findPlantTypeByName(String typeName) {
        if (typeName == null || typeName.isBlank()) {
            throw new IllegalArgumentException("Tipul plantei este invalid.");
        }
        for (PlantType type : plantService.getPlantTypes()) {
            if (type.getName().equals(typeName)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipul plantei este invalid.");
    }

    private int parseId(String idText, String message) {
        try {
            return Integer.parseInt(idText.trim());
        } catch (Exception exception) {
            throw new IllegalArgumentException(message);
        }
    }

    private String extractFirstImagePath(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String[] parts = value.split(",");
        return parts.length == 0 ? "" : parts[0].trim();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void notifyPlantsChanged() {
        if (plantsChangedNotifier != null) {
            plantsChangedNotifier.run();
        }
    }
}
