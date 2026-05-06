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
import java.util.Iterator;

public class JsonExportPlugin implements BotanicalPlugin {
    @Override
    public String getId() {
        return "export-json";
    }

    @Override
    public String getDisplayName() {
        return "Export JSON";
    }

    @Override
    public PluginCategory getCategory() {
        return PluginCategory.EXPORT;
    }

    @Override
    public String getDescription() {
        return "Exporta un snapshot complet al aplicatiei in format JSON.";
    }

    @Override
    public String getActionLabel() {
        return "Genereaza fisier JSON";
    }

    @Override
    public int getOrder() {
        return 20;
    }

    @Override
    public PluginExecutionResult execute(BotanicalPluginContext context) {
        try {
            Path exportDirectory = Files.createDirectories(context.getApplicationDirectory().resolve("exports"));
            Path jsonFile = exportDirectory.resolve("botanical-garden-export.json");
            Files.writeString(jsonFile, buildJson(context));
            return new PluginExecutionResult(
                    "Export JSON finalizat.\n" + jsonFile.toAbsolutePath(),
                    "Exportul JSON a fost generat cu succes.",
                    null
            );
        } catch (IOException exception) {
            return new PluginExecutionResult(
                    "Exportul JSON a esuat: " + exception.getMessage(),
                    "Exportul JSON a esuat.",
                    null
            );
        }
    }

    private String buildJson(BotanicalPluginContext context) {
        StringBuilder builder = new StringBuilder();
        builder.append("{\n");
        builder.append("  \"plants\": [\n");
        appendPlants(builder, context);
        builder.append("  ],\n");
        builder.append("  \"instances\": [\n");
        appendInstances(builder, context);
        builder.append("  ]\n");
        builder.append("}\n");
        return builder.toString();
    }

    private void appendPlants(StringBuilder builder, BotanicalPluginContext context) {
        Iterator<PlantDto> iterator = context.getPlants().iterator();
        while (iterator.hasNext()) {
            PlantDto plant = iterator.next();
            builder.append("    {\n");
            builder.append("      \"id\": ").append(plant.id()).append(",\n");
            builder.append("      \"name\": ").append(json(plant.name())).append(",\n");
            builder.append("      \"species\": ").append(json(plant.species())).append(",\n");
            builder.append("      \"typeName\": ").append(json(plant.typeName())).append(",\n");
            builder.append("      \"carnivorous\": ").append(plant.carnivorous()).append(",\n");
            builder.append("      \"description\": ").append(json(plant.description())).append(",\n");
            builder.append("      \"imagePaths\": [");

            for (int index = 0; index < plant.imagePaths().size(); index++) {
                if (index > 0) {
                    builder.append(", ");
                }
                builder.append(json(plant.imagePaths().get(index)));
            }

            builder.append("]\n");
            builder.append("    }");
            if (iterator.hasNext()) {
                builder.append(',');
            }
            builder.append('\n');
        }
    }

    private void appendInstances(StringBuilder builder, BotanicalPluginContext context) {
        Iterator<PlantInstanceDto> iterator = context.getPlantInstances().iterator();
        while (iterator.hasNext()) {
            PlantInstanceDto instance = iterator.next();
            builder.append("    {\n");
            builder.append("      \"id\": ").append(instance.id()).append(",\n");
            builder.append("      \"plantName\": ").append(json(instance.plantName())).append(",\n");
            builder.append("      \"plantSpecies\": ").append(json(instance.plantSpecies())).append(",\n");
            builder.append("      \"zoneName\": ").append(json(instance.zoneName())).append(",\n");
            builder.append("      \"age\": ").append(instance.age()).append(",\n");
            builder.append("      \"heightCm\": ").append(instance.heightCm()).append(",\n");
            builder.append("      \"healthStatus\": ").append(json(instance.healthStatus())).append(",\n");
            builder.append("      \"imagePath\": ").append(json(instance.imagePath())).append('\n');
            builder.append("    }");
            if (iterator.hasNext()) {
                builder.append(',');
            }
            builder.append('\n');
        }
    }

    private String json(String value) {
        String escaped = value == null ? "" : value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
        return "\"" + escaped + "\"";
    }
}
