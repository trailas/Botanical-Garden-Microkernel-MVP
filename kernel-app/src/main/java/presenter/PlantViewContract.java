package presenter;

import java.util.List;
import java.util.Map;

public interface PlantViewContract {
    void setPlantPresenter(PlantPresenter presenter);
    void displayPlants(List<Map<String, String>> plants);
    void displayPlantTypes(List<String> types);
    void showPlantMessage(String message);
    void populatePlantForm(Map<String, String> plantData);
    void clearPlantForm();
    void showPlantImagePreview(String path);
}