package presenter;

import model.Plant;
import model.PlantInstance;
import model.PlantInstanceService;
import model.PlantService;
import model.Zone;

import java.util.List;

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
        view.displayPlantsForInstances(plantService.getAllPlants());
        view.displayZones(instanceService.getZones());
    }

    public void loadInstances() {
        view.displayInstances(instanceService.getAllInstances());
    }

    public void addInstance(Plant plant, Zone zone, String ageText, String heightText, String healthStatus, String imagePath) {
        try {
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

    public void updateInstance(int id, Plant plant, Zone zone, String ageText, String heightText, String healthStatus, String imagePath) {
        try {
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

    public void deleteInstance(PlantInstance instance) {
        if (instance == null) {
            view.showInstanceMessage("Selectează un exemplar.");
            return;
        }
        try {
            instanceService.deleteInstance(instance.getId());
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
            view.displayInstances(result);
            view.showInstanceMessage(result.isEmpty() ? "Nu există exemplare pentru specia dată." : "Căutarea a fost executată.");
        } catch (IllegalArgumentException exception) {
            view.showInstanceMessage(exception.getMessage());
        }
    }

    public void clearSearch() {
        loadInstances();
        view.showInstanceMessage("Lista completă a exemplarelor a fost reîncărcată.");
    }

    public void instanceSelected(PlantInstance instance) {
        if (instance == null) {
            view.clearInstanceForm();
            return;
        }
        view.populateInstanceForm(instance);
        view.showInstanceImagePreview(instance.getImagePath());
    }

    public void previewImage(String path) {
        view.showInstanceImagePreview(path);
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
}
