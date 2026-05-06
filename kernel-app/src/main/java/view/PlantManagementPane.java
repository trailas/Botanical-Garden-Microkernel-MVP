package view;

import javafx.animation.PauseTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;
import presenter.PlantPresenter;
import presenter.PlantViewContract;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PlantManagementPane extends BorderPane implements PlantViewContract {
    private PlantPresenter presenter;

    private final TableView<Map<String, String>> table = new TableView<>();
    private final TextField nameField = new TextField();
    private final TextField speciesField = new TextField();
    private final ComboBox<String> typeCombo = new ComboBox<>();
    private final CheckBox carnivorousCheck = new CheckBox("Carnivoră");
    private final TextArea descriptionArea = new TextArea();
    private final TextField imagePathsField = new TextField();

    private final ComboBox<String> filterTypeCombo = new ComboBox<>();
    private final TextField filterSpeciesField = new TextField();
    private final ComboBox<String> filterCarnivorousCombo = new ComboBox<>();

    private final Label messageLabel = new Label();
    private final ImageView imageView = new ImageView();
    private String selectedPlantId;

    private final PauseTransition delay = new PauseTransition(Duration.millis(500));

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
    public void displayPlants(List<Map<String, String>> plants) {
        table.setItems(FXCollections.observableArrayList(plants));
    }

    @Override
    public void displayPlantTypes(List<String> types) {
        typeCombo.setItems(FXCollections.observableArrayList(types));
        filterTypeCombo.setItems(FXCollections.observableArrayList(types));
    }

    @Override
    public void showPlantMessage(String message) {
        messageLabel.setText(message);
    }

    @Override
    public void populatePlantForm(Map<String, String> plantData) {
        selectedPlantId = plantData.get("id");
        nameField.setText(plantData.getOrDefault("name", ""));
        speciesField.setText(plantData.getOrDefault("species", ""));
        typeCombo.setValue(plantData.getOrDefault("type", ""));
        carnivorousCheck.setSelected(
                Optional.ofNullable(plantData.getOrDefault("carnivorous", ""))
                        .map(String::toLowerCase)
                        .map("da"::equals)
                        .orElse(false)
        );
        descriptionArea.setText(plantData.getOrDefault("description", ""));
        imagePathsField.setText(plantData.getOrDefault("images", ""));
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
        return new HBox(8,
                buildButton("Adaugă", this::addPlant),
                buildButton("Actualizează", this::updatePlant),
                buildButton("Șterge", this::deletePlant),
                buildButton("Curăță", this::clearPlantForm)
        );
    }

    private void configureTable() {
        TableColumn<Map<String, String>, String> nameCol = new TableColumn<>("Denumire");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("name", "")));

        TableColumn<Map<String, String>, String> speciesCol = new TableColumn<>("Specie");
        speciesCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("species", "")));

        TableColumn<Map<String, String>, String> typeCol = new TableColumn<>("Tip");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("type", "")));

        TableColumn<Map<String, String>, String> carnivorousCol = new TableColumn<>("Carnivoră");
        carnivorousCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("carnivorous", "")));

        TableColumn<Map<String, String>, String> imageCol = new TableColumn<>("Imagine");
        imageCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getOrDefault("images", ""))
        );

        imageCol.setCellFactory(col -> new TableCell<>() {
            private final ImageView cellImageView = new ImageView();

            {
                cellImageView.setFitWidth(80);
                cellImageView.setFitHeight(80);
                cellImageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(String url, boolean empty) {
                super.updateItem(url, empty);

                Optional.ofNullable(empty ? null : url)
                        .filter(u -> !u.isBlank())
                        .map(PlantManagementPane.this::loadImage)
                        .ifPresentOrElse(img -> {
                            cellImageView.setImage(img);
                            setGraphic(cellImageView);
                            setAlignment(Pos.CENTER);
                        }, () -> setGraphic(null));
            }
        });

        table.getColumns().addAll(nameCol, speciesCol, typeCol, carnivorousCol, imageCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) ->
                Optional.ofNullable(presenter).ifPresent(p -> p.plantSelected(newValue))
        );
    }

    private void configurePreview() {
        imageView.setFitWidth(280);
        imageView.setFitHeight(180);
        imageView.setPreserveRatio(true);

        imagePathsField.textProperty().addListener((obs, oldValue, newValue) -> {
            delay.setOnFinished(event ->
                    Optional.ofNullable(presenter).ifPresent(p -> p.previewImage(newValue))
            );
            delay.playFromStart();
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
        Optional.ofNullable(selectedPlantId)
                .ifPresentOrElse(
                        id -> presenter.updatePlant(
                                id,
                                nameField.getText(),
                                speciesField.getText(),
                                typeCombo.getValue(),
                                carnivorousCheck.isSelected(),
                                descriptionArea.getText(),
                                imagePathsField.getText()
                        ),
                        () -> showPlantMessage("Selectează o plantă pentru actualizare.")
                );
    }

    private void deletePlant() {
        presenter.deletePlant(selectedPlantId);
    }

    private void applyFilters() {
        Map<String, Boolean> map = Map.of(
                "Da", true,
                "Nu", false
        );

        presenter.filterPlants(
                filterTypeCombo.getValue(),
                filterSpeciesField.getText(),
                map.get(filterCarnivorousCombo.getValue())
        );
    }

    private void resetFilters() {
        filterTypeCombo.getSelectionModel().clearSelection();
        filterSpeciesField.clear();
        filterCarnivorousCombo.setValue("Toate");
        presenter.clearFilters();
    }

    private Image loadImage(String rawPath) {
        return Optional.ofNullable(extractFirstImagePath(rawPath))
                .filter(p -> !p.isBlank())
                .map(p -> {
                    try {
                        return isWebUrl(p)
                                ? loadFromWeb(p)
                                : loadFromFile(p);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .orElse(null);
    }

    private Image loadFromWeb(String path) throws Exception {
        URL url = new URL(path);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);

        return connection.getResponseCode() == 429
                ? null
                : new Image(connection.getInputStream());
    }

    private Image loadFromFile(String path) {
        File file = new File(path);
        return file.exists()
                ? new Image(file.toURI().toString(), true)
                : null;
    }

    private String extractFirstImagePath(String rawPath) {
        return Optional.ofNullable(rawPath)
                .filter(p -> !p.isBlank())
                .map(p -> p.split(","))
                .map(parts -> parts.length == 0 ? "" : parts[0].trim())
                .orElse("");
    }

    private boolean isWebUrl(String path) {
        return Optional.ofNullable(path)
                .map(String::toLowerCase)
                .map(p -> p.startsWith("http://") || p.startsWith("https://"))
                .orElse(false);
    }

    private boolean isSupportedImage(String path) {
        return Optional.ofNullable(path)
                .map(String::toLowerCase)
                .map(p -> p.endsWith(".png") || p.endsWith(".jpg") || p.endsWith(".jpeg"))
                .orElse(false);
    }
}