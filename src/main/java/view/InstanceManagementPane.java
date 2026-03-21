package view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import model.Plant;
import model.PlantInstance;
import model.Zone;
import presenter.InstancePresenter;
import presenter.InstanceViewContract;

import java.io.FileInputStream;
import java.util.List;

public class InstanceManagementPane extends BorderPane implements InstanceViewContract {
    private InstancePresenter presenter;

    private final TableView<PlantInstance> table = new TableView<>();
    private final ComboBox<Plant> plantCombo = new ComboBox<>();
    private final ComboBox<Zone> zoneCombo = new ComboBox<>();
    private final TextField ageField = new TextField();
    private final TextField heightField = new TextField();
    private final TextField healthStatusField = new TextField();
    private final TextField imagePathField = new TextField();
    private final TextField speciesSearchField = new TextField();
    private final Label messageLabel = new Label();
    private final ImageView imageView = new ImageView();
    private Integer selectedInstanceId;

    public InstanceManagementPane() {
        setPadding(new Insets(12));
        setTop(buildSearch());
        setCenter(buildCenter());
        setRight(buildForm());
        configureTable();
        configurePreview();
    }

    @Override
    public void setInstancePresenter(InstancePresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void displayInstances(List<PlantInstance> instances) {
        table.setItems(FXCollections.observableArrayList(instances));
    }

    @Override
    public void displayPlantsForInstances(List<Plant> plants) {
        plantCombo.setItems(FXCollections.observableArrayList(plants));
    }

    @Override
    public void displayZones(List<Zone> zones) {
        zoneCombo.setItems(FXCollections.observableArrayList(zones));
    }

    @Override
    public void showInstanceMessage(String message) {
        messageLabel.setText(message);
    }

    @Override
    public void populateInstanceForm(PlantInstance instance) {
        selectedInstanceId = instance.getId();
        plantCombo.setValue(instance.getPlant());
        zoneCombo.setValue(instance.getZone());
        ageField.setText(String.valueOf(instance.getAge()));
        heightField.setText(String.valueOf(instance.getHeightCm()));
        healthStatusField.setText(instance.getHealthStatus());
        imagePathField.setText(instance.getImagePath());
    }

    @Override
    public void clearInstanceForm() {
        selectedInstanceId = null;
        plantCombo.getSelectionModel().clearSelection();
        zoneCombo.getSelectionModel().clearSelection();
        ageField.clear();
        heightField.clear();
        healthStatusField.clear();
        imagePathField.clear();
        table.getSelectionModel().clearSelection();
        showInstanceImagePreview("");
    }

    @Override
    public void showInstanceImagePreview(String path) {
        imageView.setImage(loadImage(path));
    }

    private Pane buildSearch() {
        HBox search = new HBox(10,
                new Label("Caută exemplare după specie"),
                speciesSearchField,
                buildButton("Caută", this::search),
                buildButton("Reset", this::resetSearch)
        );
        search.setAlignment(Pos.CENTER_LEFT);
        search.setPadding(new Insets(0, 0, 12, 0));
        return search;
    }

    private Pane buildCenter() {
        VBox box = new VBox(10, new Label("Exemplare"), table, messageLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }

    private Pane buildForm() {
        VBox form = new VBox(8,
                new Label("Formular exemplar"),
                new Label("Plantă"), plantCombo,
                new Label("Zonă"), zoneCombo,
                new Label("Vârstă"), ageField,
                new Label("Înălțime cm"), heightField,
                new Label("Stare sănătate"), healthStatusField,
                new Label("Imagine"), imagePathField,
                buildButtons(),
                new Label("Previzualizare"), imageView
        );
        form.setPadding(new Insets(0, 0, 0, 12));
        form.setPrefWidth(320);
        return form;
    }

    private Pane buildButtons() {
        return new HBox(8,
                buildButton("Adaugă", this::addInstance),
                buildButton("Actualizează", this::updateInstance),
                buildButton("Șterge", this::deleteInstance),
                buildButton("Curăță", this::clearInstanceForm)
        );
    }

    private void configureTable() {
        TableColumn<PlantInstance, String> plantCol = new TableColumn<>("Plantă");
        plantCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getPlant().getName()));

        TableColumn<PlantInstance, String> speciesCol = new TableColumn<>("Specie");
        speciesCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getPlant().getSpecies()));

        TableColumn<PlantInstance, String> zoneCol = new TableColumn<>("Zonă");
        zoneCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getZone().getName()));

        TableColumn<PlantInstance, String> ageCol = new TableColumn<>("Vârstă");
        ageCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getAge())));

        TableColumn<PlantInstance, String> heightCol = new TableColumn<>("Înălțime cm");
        heightCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getHeightCm())));

        TableColumn<PlantInstance, String> healthCol = new TableColumn<>("Stare");
        healthCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getHealthStatus()));

        TableColumn<PlantInstance, String> imageCol = new TableColumn<>("Imagine");
        imageCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getImagePath()));

        table.getColumns().addAll(plantCol, speciesCol, zoneCol, ageCol, heightCol, healthCol, imageCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (presenter != null) {
                presenter.instanceSelected(newValue);
            }
        });
    }

    private void configurePreview() {
        imageView.setFitWidth(260);
        imageView.setFitHeight(180);
        imageView.setPreserveRatio(true);
        imagePathField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (presenter != null) {
                presenter.previewImage(newValue);
            }
        });
    }

    private Button buildButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void addInstance() {
        presenter.addInstance(
                plantCombo.getValue(),
                zoneCombo.getValue(),
                ageField.getText(),
                heightField.getText(),
                healthStatusField.getText(),
                imagePathField.getText()
        );
    }

    private void updateInstance() {
        if (selectedInstanceId == null) {
            showInstanceMessage("Selectează un exemplar pentru actualizare.");
            return;
        }
        presenter.updateInstance(
                selectedInstanceId,
                plantCombo.getValue(),
                zoneCombo.getValue(),
                ageField.getText(),
                heightField.getText(),
                healthStatusField.getText(),
                imagePathField.getText()
        );
    }

    private void deleteInstance() {
        presenter.deleteInstance(table.getSelectionModel().getSelectedItem());
    }

    private void search() {
        presenter.searchBySpecies(speciesSearchField.getText());
    }

    private void resetSearch() {
        speciesSearchField.clear();
        presenter.clearSearch();
    }

    private Image loadImage(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        try {
            return new Image(new FileInputStream(path));
        } catch (Exception ignored) {
            return null;
        }
    }
}
