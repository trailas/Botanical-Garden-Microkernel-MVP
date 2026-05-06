package plugin.statistics;

import contract.BotanicalPlugin;
import contract.BotanicalPluginContext;
import contract.PluginCategory;
import contract.dto.PlantInstanceDto;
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

public class ZoneStatisticsPlugin implements BotanicalPlugin {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String getId() {
        return "statistics-by-zone";
    }

    @Override
    public String getDisplayName() {
        return "Statistici Zone";
    }

    @Override
    public PluginCategory getCategory() {
        return PluginCategory.STATISTICS;
    }

    @Override
    public String getDescription() {
        return "Numarul de exemplare grupate dupa zona.";
    }

    @Override
    public String getActionLabel() {
        return "Calculeaza statistica";
    }

    @Override
    public int getOrder() {
        return 20;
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

        for (PlantInstanceDto instance : context.getPlantInstances()) {
            String zone = instance.zoneName().isBlank() ? "Necunoscuta" : instance.zoneName();
            counts.merge(zone, 1, Integer::sum);
        }

        return counts;
    }

    private String buildStatistics(BotanicalPluginContext context, Map<String, Integer> counts) {
        StringBuilder builder = new StringBuilder("Exemplare pe zona:\n");
        counts.forEach((zone, count) -> builder.append(zone).append(": ").append(count).append('\n'));
        builder.append("Total exemplare: ").append(context.getPlantInstances().size());
        return builder.toString();
    }

    private PluginChartModel buildChartModel(Map<String, Integer> counts) {
        List<PluginChartEntry> entries = new ArrayList<>();
        counts.forEach((zone, count) -> entries.add(new PluginChartEntry(zone, count)));
        return new PluginChartModel(
                PluginChartType.PIE,
                "Distributie exemplare pe zone",
                "",
                "",
                entries
        );
    }
}
