package plugin.statistics;

import contract.BotanicalPlugin;
import contract.BotanicalPluginContext;
import contract.PluginCategory;
import contract.dto.PluginChartEntry;
import contract.dto.PluginChartModel;
import contract.dto.PluginChartType;
import contract.dto.PluginExecutionResult;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CarnivorousStatisticsPlugin implements BotanicalPlugin {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String getId() {
        return "statistics-carnivorous";
    }

    @Override
    public String getDisplayName() {
        return "Statistici Carnivore";
    }

    @Override
    public PluginCategory getCategory() {
        return PluginCategory.STATISTICS;
    }

    @Override
    public String getDescription() {
        return "Raport intre plante carnivore si necarnivore.";
    }

    @Override
    public String getActionLabel() {
        return "Calculeaza statistica";
    }

    @Override
    public int getOrder() {
        return 30;
    }

    @Override
    public boolean autoExecuteOnOpen() {
        return true;
    }

    @Override
    public PluginExecutionResult execute(BotanicalPluginContext context) {
        long carnivorousCount = context.getPlants().stream()
                .filter(plant -> plant.carnivorous())
                .count();
        long totalCount = context.getPlants().size();
        long nonCarnivorousCount = totalCount - carnivorousCount;

        return new PluginExecutionResult(
                buildStatistics(carnivorousCount, nonCarnivorousCount, totalCount),
                "Statistica actualizata la " + LocalTime.now().format(TIME_FORMATTER) + ".",
                buildChartModel(carnivorousCount, nonCarnivorousCount)
        );
    }

    private String buildStatistics(long carnivorousCount, long nonCarnivorousCount, long totalCount) {
        double percentage = totalCount == 0 ? 0.0 : (carnivorousCount * 100.0) / totalCount;

        return "Plante carnivore: " + carnivorousCount + "\n"
                + "Plante necarnivore: " + nonCarnivorousCount + "\n"
                + "Total plante: " + totalCount + "\n"
                + "Procent carnivore: " + String.format("%.2f", percentage) + "%";
    }

    private PluginChartModel buildChartModel(long carnivorousCount, long nonCarnivorousCount) {
        return new PluginChartModel(
                PluginChartType.PIE,
                "Raport carnivore vs necarnivore",
                "",
                "",
                List.of(
                        new PluginChartEntry("Carnivore", carnivorousCount),
                        new PluginChartEntry("Necarnivore", nonCarnivorousCount)
                )
        );
    }
}
