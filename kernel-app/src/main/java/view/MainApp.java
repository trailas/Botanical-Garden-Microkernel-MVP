package view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import model.BootstrapData;
import model.DatabaseConnection;
import model.PlantInstanceRepository;
import model.PlantInstanceService;
import model.PlantRepository;
import model.PlantService;
import model.PlantTypeRepository;
import model.ZoneRepository;
import presenter.DefaultBotanicalPluginContext;
import presenter.InstancePresenter;
import presenter.MainPresenter;
import presenter.PluginViewItem;
import presenter.PlantPresenter;
import presenter.ServicePluginLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        Path applicationDirectory = resolveApplicationDirectory();
        createApplicationDirectories(applicationDirectory);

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

        InstancePresenter instancePresenter = new InstancePresenter(instancePane, plantInstanceService, plantService);
        PlantPresenter plantPresenter = new PlantPresenter(plantPane, plantService, instancePresenter::loadPlantsAndZones);
        instancePresenter.initialize();
        plantPresenter.initialize();

        TabPane tabPane = new TabPane();
        Tab plantTab = new Tab("Administrare Plante", plantPane);
        plantTab.setClosable(false);
        Tab instanceTab = new Tab("Administrare Exemplare", instancePane);
        instanceTab.setClosable(false);
        tabPane.getTabs().addAll(plantTab, instanceTab);

        Label messageLabel = new Label();
        BorderPane root = new BorderPane(tabPane);
        root.setPadding(new Insets(12));
        root.setBottom(messageLabel);
        BorderPane.setMargin(messageLabel, new Insets(12, 0, 0, 0));

        DefaultBotanicalPluginContext context = new DefaultBotanicalPluginContext(
                plantService,
                plantInstanceService,
                applicationDirectory
        );
        MainPresenter mainPresenter = new MainPresenter(
                new ServicePluginLoader(),
                context,
                applicationDirectory.resolve("plugins")
        );
        PluginPaneFactory pluginPaneFactory = new PluginPaneFactory();

        for (PluginViewItem pluginTab : mainPresenter.loadPluginTabs()) {
            Tab tab = new Tab(pluginTab.title(), pluginPaneFactory.createContent(pluginTab.plugin(), context));
            tab.setClosable(false);
            tabPane.getTabs().add(tab);
        }
        messageLabel.setText(mainPresenter.getStatusMessage());

        Scene scene = new Scene(root, 1400, 760);
        stage.setScene(scene);
        stage.setTitle("Botanical Garden Management System - Tema 3 - Microkernel MVP");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private Path resolveApplicationDirectory() {
        Path workingDirectory = Path.of("").toAbsolutePath().normalize();
        Path fileName = workingDirectory.getFileName();

        if (fileName != null && "kernel-app".equalsIgnoreCase(fileName.toString()) && workingDirectory.getParent() != null) {
            return workingDirectory.getParent();
        }

        return workingDirectory;
    }

    private void createApplicationDirectories(Path applicationDirectory) {
        try {
            Files.createDirectories(applicationDirectory.resolve("plugins"));
            Files.createDirectories(applicationDirectory.resolve("exports"));
        } catch (Exception exception) {
            throw new RuntimeException("Nu s-au putut crea directoarele aplicatiei.", exception);
        }
    }
}
