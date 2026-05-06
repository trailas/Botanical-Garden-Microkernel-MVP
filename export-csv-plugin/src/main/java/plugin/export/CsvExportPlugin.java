package plugin.export;

import contract.BotanicalPlugin;
import contract.BotanicalPluginContext;
import contract.PluginCategory;
import contract.dto.PlantDto;
import contract.dto.PlantInstanceDto;
import contract.dto.PluginExecutionResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CsvExportPlugin implements BotanicalPlugin {
    @Override
    public String getId() {
        return "export-csv";
    }

    @Override
    public String getDisplayName() {
        return "Export CSV";
    }

    @Override
    public PluginCategory getCategory() {
        return PluginCategory.EXPORT;
    }

    @Override
    public String getDescription() {
        return "Exporta plantele si exemplarele in doua fisiere CSV separate.";
    }

    @Override
    public String getActionLabel() {
        return "Genereaza fisiere CSV";
    }

    @Override
    public int getOrder() {
        return 10;
    }

    @Override
    public PluginExecutionResult execute(BotanicalPluginContext context) {
        try {
            Path exportDirectory = Files.createDirectories(context.getApplicationDirectory().resolve("exports"));
            Path plantsFile = exportDirectory.resolve("plants-export.csv");
            Path instancesFile = exportDirectory.resolve("instances-export.csv");

            Files.writeString(plantsFile, buildPlantsCsv(context));
            Files.writeString(instancesFile, buildInstancesCsv(context));

            return new PluginExecutionResult(
                    "Export CSV finalizat.\n"
                            + plantsFile.toAbsolutePath() + "\n"
                            + instancesFile.toAbsolutePath(),
                    "Exportul CSV a fost generat cu succes.",
                    null
            );
        } catch (IOException exception) {
            return new PluginExecutionResult(
                    "Exportul CSV a esuat: " + exception.getMessage(),
                    "Exportul CSV a esuat.",
                    null
            );
        }
    }

    private String buildPlantsCsv(BotanicalPluginContext context) {
        StringBuilder builder = new StringBuilder();
        builder.append("id,name,species,type,carnivorous,description,images").append(System.lineSeparator());

        for (PlantDto plant : context.getPlants()) {
            builder.append(plant.id()).append(',')
                    .append(csv(plant.name())).append(',')
                    .append(csv(plant.species())).append(',')
                    .append(csv(plant.typeName())).append(',')
                    .append(plant.carnivorous()).append(',')
                    .append(csv(plant.description())).append(',')
                    .append(csv(String.join(" | ", plant.imagePaths())))
                    .append(System.lineSeparator());
        }

        return builder.toString();
    }

    private String buildInstancesCsv(BotanicalPluginContext context) {
        StringBuilder builder = new StringBuilder();
        builder.append("id,plantName,plantSpecies,zone,age,heightCm,healthStatus,imagePath")
                .append(System.lineSeparator());

        for (PlantInstanceDto instance : context.getPlantInstances()) {
            builder.append(instance.id()).append(',')
                    .append(csv(instance.plantName())).append(',')
                    .append(csv(instance.plantSpecies())).append(',')
                    .append(csv(instance.zoneName())).append(',')
                    .append(instance.age()).append(',')
                    .append(instance.heightCm()).append(',')
                    .append(csv(instance.healthStatus())).append(',')
                    .append(csv(instance.imagePath()))
                    .append(System.lineSeparator());
        }

        return builder.toString();
    }

    private String csv(String value) {
        String escaped = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
