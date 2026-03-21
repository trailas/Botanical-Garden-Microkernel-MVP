package presenter;

import model.Plant;
import model.PlantInstance;
import model.Zone;

import java.util.List;

public interface InstanceViewContract {
    void setInstancePresenter(InstancePresenter presenter);
    void displayInstances(List<PlantInstance> instances);
    void displayPlantsForInstances(List<Plant> plants);
    void displayZones(List<Zone> zones);
    void showInstanceMessage(String message);
    void populateInstanceForm(PlantInstance instance);
    void clearInstanceForm();
    void showInstanceImagePreview(String path);
}
