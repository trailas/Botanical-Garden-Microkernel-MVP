package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import model.BootstrapData;
import model.DatabaseConnection;
import model.PlantInstanceRepository;
import model.PlantInstanceService;
import model.PlantRepository;
import model.PlantService;
import model.PlantTypeRepository;
import model.ZoneRepository;
import presenter.InstancePresenter;
import presenter.PlantPresenter;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        DatabaseConnection.initializeDatabase();
        BootstrapData.seed();

        PlantRepository plantRepository = new PlantRepository();
        PlantTypeRepository plantTypeRepository = new PlantTypeRepository();
        ZoneRepository zoneRepository = new ZoneRepository();
        PlantInstanceRepository plantInstanceRepository = new PlantInstanceRepository();

        PlantService plantService = new PlantService(plantRepository, plantTypeRepository);
        PlantInstanceService plantInstanceService = new PlantInstanceService(plantInstanceRepository, plantRepository, zoneRepository);

        PlantManagementPane plantPane = new PlantManagementPane();
        InstanceManagementPane instancePane = new InstanceManagementPane();

        PlantPresenter plantPresenter = new PlantPresenter(plantPane, plantService);
        InstancePresenter instancePresenter = new InstancePresenter(instancePane, plantInstanceService, plantService);
        plantPresenter.initialize();
        instancePresenter.initialize();

        TabPane tabPane = new TabPane();
        Tab plantTab = new Tab("Administrare Plante", plantPane);
        plantTab.setClosable(false);
        Tab instanceTab = new Tab("Administrare Exemplare", instancePane);
        instanceTab.setClosable(false);
        tabPane.getTabs().addAll(plantTab, instanceTab);

        Scene scene = new Scene(tabPane, 1400, 760);
        stage.setScene(scene);
        stage.setTitle("Botanical Garden Management System - MVP");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
