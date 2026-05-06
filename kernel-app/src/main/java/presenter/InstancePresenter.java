package presenter;

import model.Plant;
import model.PlantInstance;
import model.PlantInstanceService;
import model.PlantService;
import model.Zone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InstancePresenter {
    private final InstanceViewContract view;
    private final PlantInstanceService instanceService;
    private final PlantService plantService;

    public InstancePresenter(InstanceViewContract view, PlantInstanceService instanceService, PlantService plantService) {
        this.view = view;
        this.instanceService = instanceService;
        this.plantService = plantService;
        this.view.setInstancePresenter(this);
    }

    public void initialize() {
        loadPlantsAndZones();
        loadInstances();
    }

    public void loadPlantsAndZones() {
        List<String> plantOptions = new ArrayList<>();
        for (Plant plant : plantService.getAllPlants()) {
            plantOptions.add(toPlantOption(plant));
        }

        List<String> zoneOptions = new ArrayList<>();
        for (Zone zone : instanceService.getZones()) {
            zoneOptions.add(zone.getName());
        }

        view.displayPlantsForInstances(plantOptions);
        view.displayZones(zoneOptions);
    }

    public void loadInstances() {
        view.displayInstances(toInstanceRows(instanceService.getAllInstances()));
    }

    public void addInstance(String plantDisplay, String zoneName, String ageText, String heightText, String healthStatus, String imagePath) {
        try {
            Plant plant = findPlantByDisplay(plantDisplay);
            Zone zone = findZoneByName(zoneName);
            int age = parseAge(ageText);
            double height = parseHeight(heightText);

            instanceService.addInstance(plant, zone, age, height, healthStatus, imagePath);
            view.showInstanceMessage("Exemplarul a fost adăugat.");
            view.clearInstanceForm();
            loadInstances();
        } catch (IllegalArgumentException exception) {
            view.showInstanceMessage(exception.getMessage());
        }
    }

    public void updateInstance(String idText, String plantDisplay, String zoneName, String ageText, String heightText, String healthStatus, String imagePath) {
        try {
            int id = parseId(idText, "Exemplarul selectat este invalid.");
            Plant plant = findPlantByDisplay(plantDisplay);
            Zone zone = findZoneByName(zoneName);
            int age = parseAge(ageText);
            double height = parseHeight(heightText);

            instanceService.updateInstance(id, plant, zone, age, height, healthStatus, imagePath);
            view.showInstanceMessage("Exemplarul a fost actualizat.");
            view.clearInstanceForm();
            loadInstances();
        } catch (IllegalArgumentException exception) {
            view.showInstanceMessage(exception.getMessage());
        }
    }

    public void deleteInstance(String idText) {
        if (idText == null || idText.isBlank()) {
            view.showInstanceMessage("Selectează un exemplar.");
            return;
        }
        try {
            int id = parseId(idText, "Exemplarul selectat este invalid.");
            instanceService.deleteInstance(id);
            view.showInstanceMessage("Exemplarul a fost șters.");
            view.clearInstanceForm();
            loadInstances();
        } catch (IllegalArgumentException exception) {
            view.showInstanceMessage(exception.getMessage());
        }
    }

    public void searchBySpecies(String species) {
        try {
            List<PlantInstance> result = instanceService.searchBySpecies(species);
            view.displayInstances(toInstanceRows(result));
            view.showInstanceMessage(result.isEmpty() ? "Nu există exemplare pentru specia dată." : "Căutarea a fost executată.");
        } catch (IllegalArgumentException exception) {
            view.showInstanceMessage(exception.getMessage());
        }
    }

    public void clearSearch() {
        loadInstances();
        view.showInstanceMessage("Lista completă a exemplarelor a fost reîncărcată.");
    }

    public void instanceSelected(Map<String, String> instanceRow) {
        if (instanceRow == null) {
            view.clearInstanceForm();
            return;
        }
        view.populateInstanceForm(instanceRow);
        view.showInstanceImagePreview(instanceRow.getOrDefault("image", ""));
    }

    public void previewImage(String path) {
        view.showInstanceImagePreview(path == null ? "" : path.trim());
    }

    private List<Map<String, String>> toInstanceRows(List<PlantInstance> instances) {
        List<Map<String, String>> rows = new ArrayList<>();
        for (PlantInstance instance : instances) {
            Map<String, String> row = new HashMap<>();
            row.put("id", String.valueOf(instance.getId()));
            row.put("plant", toPlantOption(instance.getPlant()));
            row.put("species", instance.getPlant() == null ? "" : safe(instance.getPlant().getSpecies()));
            row.put("zone", instance.getZone() == null ? "" : safe(instance.getZone().getName()));
            row.put("age", String.valueOf(instance.getAge()));
            row.put("height", String.valueOf(instance.getHeightCm()));
            row.put("healthStatus", safe(instance.getHealthStatus()));
            row.put("image", safe(instance.getImagePath()));
            rows.add(row);
        }
        return rows;
    }

    private String toPlantOption(Plant plant) {
        if (plant == null) {
            return "";
        }
        return safe(plant.getName()) + " | " + safe(plant.getSpecies());
    }

    private Plant findPlantByDisplay(String plantDisplay) {
        if (plantDisplay == null || plantDisplay.isBlank()) {
            throw new IllegalArgumentException("Planta selectată este invalidă.");
        }
        for (Plant plant : plantService.getAllPlants()) {
            if (toPlantOption(plant).equals(plantDisplay)) {
                return plant;
            }
        }
        throw new IllegalArgumentException("Planta selectată este invalidă.");
    }

    private Zone findZoneByName(String zoneName) {
        if (zoneName == null || zoneName.isBlank()) {
            throw new IllegalArgumentException("Zona selectată este invalidă.");
        }
        for (Zone zone : instanceService.getZones()) {
            if (zone.getName().equals(zoneName)) {
                return zone;
            }
        }
        throw new IllegalArgumentException("Zona selectată este invalidă.");
    }

    private int parseId(String idText, String message) {
        try {
            return Integer.parseInt(idText.trim());
        } catch (Exception exception) {
            throw new IllegalArgumentException(message);
        }
    }

    private int parseAge(String ageText) {
        try {
            return Integer.parseInt(ageText.trim());
        } catch (Exception exception) {
            throw new IllegalArgumentException("Vârsta trebuie să fie număr întreg.");
        }
    }

    private double parseHeight(String heightText) {
        try {
            return Double.parseDouble(heightText.trim());
        } catch (Exception exception) {
            throw new IllegalArgumentException("Înălțimea trebuie să fie număr.");
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}