package presenter;

import model.Plant;
import model.PlantType;

import java.util.List;

public interface PlantViewContract {
    void setPlantPresenter(PlantPresenter presenter);
    void displayPlants(List<Plant> plants);
    void displayPlantTypes(List<PlantType> types);
    void showPlantMessage(String message);
    void populatePlantForm(Plant plant);
    void clearPlantForm();
    void showPlantImagePreview(String path);
}
