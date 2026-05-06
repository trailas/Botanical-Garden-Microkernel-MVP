package presenter;

import contract.BotanicalPluginContext;
import contract.dto.PlantDto;
import contract.dto.PlantInstanceDto;
import model.Plant;
import model.PlantImage;
import model.PlantInstance;
import model.PlantInstanceService;
import model.PlantService;

import java.nio.file.Path;
import java.util.List;

public class DefaultBotanicalPluginContext implements BotanicalPluginContext {
    private final PlantService plantService;
    private final PlantInstanceService plantInstanceService;
    private final Path applicationDirectory;

    public DefaultBotanicalPluginContext(PlantService plantService,
                                         PlantInstanceService plantInstanceService,
                                         Path applicationDirectory) {
        this.plantService = plantService;
        this.plantInstanceService = plantInstanceService;
        this.applicationDirectory = applicationDirectory;
    }

    @Override
    public List<PlantDto> getPlants() {
        return plantService.getAllPlants().stream()
                .map(this::toPlantDto)
                .toList();
    }

    @Override
    public List<PlantInstanceDto> getPlantInstances() {
        return plantInstanceService.getAllInstances().stream()
                .map(this::toPlantInstanceDto)
                .toList();
    }

    @Override
    public Path getApplicationDirectory() {
        return applicationDirectory;
    }

    private PlantDto toPlantDto(Plant plant) {
        return new PlantDto(
                plant.getId(),
                safe(plant.getName()),
                safe(plant.getSpecies()),
                plant.getType() == null ? "" : safe(plant.getType().getName()),
                plant.isCarnivorous(),
                safe(plant.getDescription()),
                plant.getImages().stream()
                        .map(PlantImage::getPath)
                        .map(this::safe)
                        .toList()
        );
    }

    private PlantInstanceDto toPlantInstanceDto(PlantInstance instance) {
        return new PlantInstanceDto(
                instance.getId(),
                instance.getPlant() == null ? "" : safe(instance.getPlant().getName()),
                instance.getPlant() == null ? "" : safe(instance.getPlant().getSpecies()),
                instance.getZone() == null ? "" : safe(instance.getZone().getName()),
                instance.getAge(),
                instance.getHeightCm(),
                safe(instance.getHealthStatus()),
                safe(instance.getImagePath())
        );
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
