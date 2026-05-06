package contract.dto;

import java.util.List;

public record PluginChartModel(
        PluginChartType type,
        String title,
        String xAxisLabel,
        String yAxisLabel,
        List<PluginChartEntry> entries
) {
    public PluginChartModel {
        entries = List.copyOf(entries);
    }
}
