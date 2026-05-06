package presenter;

import java.util.List;
import java.util.Map;

public interface InstanceViewContract {
    void setInstancePresenter(InstancePresenter presenter);
    void displayInstances(List<Map<String, String>> instances);
    void displayPlantsForInstances(List<String> plants);
    void displayZones(List<String> zones);
    void showInstanceMessage(String message);
    void populateInstanceForm(Map<String, String> instanceData);
    void clearInstanceForm();
    void showInstanceImagePreview(String path);
}