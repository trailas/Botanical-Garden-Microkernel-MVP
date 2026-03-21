package view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import model.Plant;
import model.PlantType;
import presenter.PlantPresenter;
import presenter.PlantViewContract;

import java.io.FileInputStream;
import java.util.List;

public class PlantManagementPane extends BorderPane implements PlantViewContract {
    private PlantPresenter presenter;

    private final TableView<Plant> table = new TableView<>();
    private final TextField nameField = new TextField();
    private final TextField speciesField = new TextField();
    private final ComboBox<PlantType> typeCombo = new ComboBox<>();
    private final CheckBox carnivorousCheck = new CheckBox("Carnivoră");
    private final TextArea descriptionArea = new TextArea();
    private final TextField imagePathsField = new TextField();

    private final ComboBox<PlantType> filterTypeCombo = new ComboBox<>();
    private final TextField filterSpeciesField = new TextField();
    private final ComboBox<String> filterCarnivorousCombo = new ComboBox<>();

    private final Label messageLabel = new Label();
    private final ImageView imageView = new ImageView();
    private Integer selectedPlantId;

    public PlantManagementPane() {
        setPadding(new Insets(12));
        setCenter(buildCenter());
        setRight(buildForm());
        setTop(buildFilters());
        configureTable();
        configurePreview();
    }

    @Override
    public void setPlantPresenter(PlantPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void displayPlants(List<Plant> plants) {
        table.setItems(FXCollections.observableArrayList(plants));
    }

    @Override
    public void displayPlantTypes(List<PlantType> types) {
        typeCombo.setItems(FXCollections.observableArrayList(types));
        filterTypeCombo.setItems(FXCollections.observableArrayList(types));
    }

    @Override
    public void showPlantMessage(String message) {
        messageLabel.setText(message);
    }

    @Override
    public void populatePlantForm(Plant plant) {
        selectedPlantId = plant.getId();
        nameField.setText(plant.getName());
        speciesField.setText(plant.getSpecies());
        typeCombo.setValue(plant.getType());
        carnivorousCheck.setSelected(plant.isCarnivorous());
        descriptionArea.setText(plant.getDescription());
        imagePathsField.setText(plant.getImagePathsAsText());
    }

    @Override
    public void clearPlantForm() {
        selectedPlantId = null;
        nameField.clear();
        speciesField.clear();
        typeCombo.getSelectionModel().clearSelection();
        carnivorousCheck.setSelected(false);
        descriptionArea.clear();
        imagePathsField.clear();
        table.getSelectionModel().clearSelection();
        showPlantImagePreview("");
    }

    @Override
    public void showPlantImagePreview(String path) {
        imageView.setImage(loadImage(path));
    }

    private Pane buildCenter() {
        VBox box = new VBox(10, new Label("Plante"), table, messageLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }

    private Pane buildForm() {
        descriptionArea.setPrefRowCount(5);
        VBox form = new VBox(8,
                new Label("Formular plantă"),
                new Label("Denumire"), nameField,
                new Label("Specie"), speciesField,
                new Label("Tip"), typeCombo,
                carnivorousCheck,
                new Label("Descriere"), descriptionArea,
                new Label("Căi imagini separate prin virgulă"), imagePathsField,
                buildFormButtons(),
                new Label("Previzualizare"),
                imageView
        );
        form.setPadding(new Insets(0, 0, 0, 12));
        form.setPrefWidth(340);
        return form;
    }

    private Pane buildFilters() {
        filterCarnivorousCombo.setItems(FXCollections.observableArrayList("Toate", "Da", "Nu"));
        filterCarnivorousCombo.setValue("Toate");
        HBox filters = new HBox(10,
                new Label("Filtru tip"), filterTypeCombo,
                new Label("Filtru specie"), filterSpeciesField,
                new Label("Carnivore"), filterCarnivorousCombo,
                buildButton("Aplică", this::applyFilters),
                buildButton("Reset", this::resetFilters)
        );
        filters.setPadding(new Insets(0, 0, 12, 0));
        filters.setAlignment(Pos.CENTER_LEFT);
        return filters;
    }

    private Pane buildFormButtons() {
        HBox buttons = new HBox(8,
                buildButton("Adaugă", this::addPlant),
                buildButton("Actualizează", this::updatePlant),
                buildButton("Șterge", this::deletePlant),
                buildButton("Curăță", this::clearPlantForm)
        );
        return buttons;
    }

    private void configureTable() {
        TableColumn<Plant, String> nameCol = new TableColumn<>("Denumire");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));

        TableColumn<Plant, String> speciesCol = new TableColumn<>("Specie");
        speciesCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getSpecies()));

        TableColumn<Plant, String> typeCol = new TableColumn<>("Tip");
        typeCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getType().getName()));

        TableColumn<Plant, String> carnivorousCol = new TableColumn<>("Carnivoră");
        carnivorousCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().isCarnivorous() ? "Da" : "Nu"));

        TableColumn<Plant, String> imageCol = new TableColumn<>("Imagini");
        imageCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getImagePathsAsText()));

        table.getColumns().addAll(nameCol, speciesCol, typeCol, carnivorousCol, imageCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (presenter != null) {
                presenter.plantSelected(newValue);
            }
        });
    }

    private void configurePreview() {
        imageView.setFitWidth(280);
        imageView.setFitHeight(180);
        imageView.setPreserveRatio(true);
        imagePathsField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (presenter != null) {
                String firstPath = newValue == null ? "" : newValue.split(",")[0].trim();
                presenter.previewImage(firstPath);
            }
        });
    }

    private Button buildButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void addPlant() {
        presenter.addPlant(
                nameField.getText(),
                speciesField.getText(),
                typeCombo.getValue(),
                carnivorousCheck.isSelected(),
                descriptionArea.getText(),
                imagePathsField.getText()
        );
    }

    private void updatePlant() {
        if (selectedPlantId == null) {
            showPlantMessage("Selectează o plantă pentru actualizare.");
            return;
        }
        presenter.updatePlant(
                selectedPlantId,
                nameField.getText(),
                speciesField.getText(),
                typeCombo.getValue(),
                carnivorousCheck.isSelected(),
                descriptionArea.getText(),
                imagePathsField.getText()
        );
    }

    private void deletePlant() {
        presenter.deletePlant(table.getSelectionModel().getSelectedItem());
    }

    private void applyFilters() {
        PlantType type = filterTypeCombo.getValue();
        String carnText = filterCarnivorousCombo.getValue();
        Boolean carnivorous = null;
        if ("Da".equals(carnText)) {
            carnivorous = true;
        } else if ("Nu".equals(carnText)) {
            carnivorous = false;
        }
        presenter.filterPlants(type == null ? null : type.getName(), filterSpeciesField.getText(), carnivorous);
    }

    private void resetFilters() {
        filterTypeCombo.getSelectionModel().clearSelection();
        filterSpeciesField.clear();
        filterCarnivorousCombo.setValue("Toate");
        presenter.clearFilters();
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
