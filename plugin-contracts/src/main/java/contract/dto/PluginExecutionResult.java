package contract.dto;

public record PluginExecutionResult(
        String contentText,
        String statusText,
        PluginChartModel chartModel
) {
}
