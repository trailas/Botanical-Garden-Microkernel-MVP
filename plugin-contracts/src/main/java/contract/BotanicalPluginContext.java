package contract;

import contract.dto.PlantDto;
import contract.dto.PlantInstanceDto;

import java.nio.file.Path;
import java.util.List;

public interface BotanicalPluginContext {
    List<PlantDto> getPlants();
    List<PlantInstanceDto> getPlantInstances();
    Path getApplicationDirectory();
}
