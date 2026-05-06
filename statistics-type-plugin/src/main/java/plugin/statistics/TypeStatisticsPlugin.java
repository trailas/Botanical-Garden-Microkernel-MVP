package plugin.statistics;

import contract.BotanicalPlugin;
import contract.BotanicalPluginContext;
import contract.PluginCategory;
import contract.dto.PlantDto;
import contract.dto.PluginChartEntry;
import contract.dto.PluginChartModel;
import contract.dto.PluginChartType;
import contract.dto.PluginExecutionResult;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class TypeStatisticsPlugin implements BotanicalPlugin {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String getId() {
        return "statistics-by-type";
    }

    @Override
    public String getDisplayName() {
        return "Statistici Tipuri";
    }

    @Override
    public PluginCategory getCategory() {
        return PluginCategory.STATISTICS;
    }

    @Override
    public String getDescription() {
        return "Numarul de plante grupate dupa tip.";
    }

    @Override
    public String getActionLabel() {
        return "Calculeaza statistica";
    }

    @Override
    public int getOrder() {
        return 10;
    }

    @Override
    public boolean autoExecuteOnOpen() {
        return true;
    }

    @Override
    public PluginExecutionResult execute(BotanicalPluginContext context) {
        Map<String, Integer> counts = buildCounts(context);
        return new PluginExecutionResult(
                buildStatistics(context, counts),
                "Statistica actualizata la " + LocalTime.now().format(TIME_FORMATTER) + ".",
                buildChartModel(counts)
        );
    }

    private Map<String, Integer> buildCounts(BotanicalPluginContext context) {
        Map<String, Integer> counts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (PlantDto plant : context.getPlants()) {
            String type = plant.typeName().isBlank() ? "Necunoscut" : plant.typeName();
            counts.merge(type, 1, Integer::sum);
        }

        return counts;
    }

    private String buildStatistics(BotanicalPluginContext context, Map<String, Integer> counts) {
        StringBuilder builder = new StringBuilder("Plante pe tip:\n");
        counts.forEach((type, count) -> builder.append(type).append(": ").append(count).append('\n'));
        builder.append("Total plante: ").append(context.getPlants().size());
        return builder.toString();
    }

    private PluginChartModel buildChartModel(Map<String, Integer> counts) {
        List<PluginChartEntry> entries = new ArrayList<>();
        counts.forEach((type, count) -> entries.add(new PluginChartEntry(type, count)));
        return new PluginChartModel(
                PluginChartType.BAR,
                "Distributie plante pe tip",
                "Tip planta",
                "Numar plante",
                entries
        );
    }
}
