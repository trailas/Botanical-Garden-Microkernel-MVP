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
import presenter.InstancePresenter;
import presenter.InstanceViewContract;

import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InstanceManagementPane extends BorderPane implements InstanceViewContract {
    private InstancePresenter presenter;

    private final TableView<Map<String, String>> table = new TableView<>();
    private final ComboBox<String> plantCombo = new ComboBox<>();
    private final ComboBox<String> zoneCombo = new ComboBox<>();
    private final TextField ageField = new TextField();
    private final TextField heightField = new TextField();
    private final TextField healthStatusField = new TextField();
    private final TextField imagePathField = new TextField();
    private final TextField speciesSearchField = new TextField();
    private final Label messageLabel = new Label();
    private final ImageView imageView = new ImageView();
    private String selectedInstanceId;

    private final PauseTransition delay = new PauseTransition(Duration.millis(500));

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
    public void displayInstances(List<Map<String, String>> instances) {
        table.setItems(FXCollections.observableArrayList(instances));
    }

    @Override
    public void displayPlantsForInstances(List<String> plants) {
        plantCombo.setItems(FXCollections.observableArrayList(plants));
    }

    @Override
    public void displayZones(List<String> zones) {
        zoneCombo.setItems(FXCollections.observableArrayList(zones));
    }

    @Override
    public void showInstanceMessage(String message) {
        messageLabel.setText(message);
    }

    @Override
    public void populateInstanceForm(Map<String, String> instanceData) {
        selectedInstanceId = instanceData.get("id");
        plantCombo.setValue(instanceData.getOrDefault("plant", ""));
        zoneCombo.setValue(instanceData.getOrDefault("zone", ""));
        ageField.setText(instanceData.getOrDefault("age", ""));
        heightField.setText(instanceData.getOrDefault("height", ""));
        healthStatusField.setText(instanceData.getOrDefault("healthStatus", ""));
        imagePathField.setText(instanceData.getOrDefault("image", ""));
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
                new Label("Caută după specie"),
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
        TableColumn<Map<String, String>, String> plantCol = new TableColumn<>("Plantă");
        plantCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("plant", "")));

        TableColumn<Map<String, String>, String> speciesCol = new TableColumn<>("Specie");
        speciesCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("species", "")));

        TableColumn<Map<String, String>, String> zoneCol = new TableColumn<>("Zonă");
        zoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("zone", "")));

        TableColumn<Map<String, String>, String> imageCol = new TableColumn<>("Imagine");
        imageCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("image", "")));

        imageCol.setCellFactory(col -> new TableCell<>() {
            private final ImageView cellImgView = new ImageView();
            {
                cellImgView.setFitWidth(60);
                cellImgView.setFitHeight(60);
                cellImgView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(String path, boolean empty) {
                super.updateItem(path, empty);

                Optional.ofNullable(empty ? null : path)
                        .filter(p -> !p.isBlank())
                        .map(InstanceManagementPane.this::loadImage)
                        .ifPresentOrElse(img -> {
                            cellImgView.setImage(img);
                            setGraphic(cellImgView);
                            setAlignment(Pos.CENTER);
                        }, () -> setGraphic(null));
            }
        });

        table.getColumns().addAll(plantCol, speciesCol, zoneCol, imageCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) ->
                Optional.ofNullable(presenter).ifPresent(p -> p.instanceSelected(newValue))
        );
    }

    private void configurePreview() {
        imageView.setFitWidth(260);
        imageView.setFitHeight(180);
        imageView.setPreserveRatio(true);

        imagePathField.textProperty().addListener((obs, oldValue, newValue) -> {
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
        Optional.ofNullable(selectedInstanceId)
                .ifPresentOrElse(
                        id -> presenter.updateInstance(
                                id,
                                plantCombo.getValue(),
                                zoneCombo.getValue(),
                                ageField.getText(),
                                heightField.getText(),
                                healthStatusField.getText(),
                                imagePathField.getText()
                        ),
                        () -> showInstanceMessage("Selectează un exemplar pentru actualizare.")
                );
    }

    private void deleteInstance() {
        presenter.deleteInstance(selectedInstanceId);
    }

    private void search() {
        presenter.searchBySpecies(speciesSearchField.getText());
    }

    private void resetSearch() {
        speciesSearchField.clear();
        presenter.clearSearch();
    }

    private Image loadImage(String path) {
        return Optional.ofNullable(path)
                .map(String::trim)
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

    private Image loadFromWeb(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);

        return connection.getResponseCode() == HttpURLConnection.HTTP_OK
                ? new Image(connection.getInputStream())
                : null;
    }

    private Image loadFromFile(String path) {
        File file = new File(path);
        return file.exists()
                ? new Image(file.toURI().toString(), true)
                : null;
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