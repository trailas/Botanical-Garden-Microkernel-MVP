package view;

import contract.BotanicalPlugin;
import contract.BotanicalPluginContext;
import contract.dto.PluginChartEntry;
import contract.dto.PluginChartModel;
import contract.dto.PluginChartType;
import contract.dto.PluginExecutionResult;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PluginPaneFactory {
    public Node createContent(BotanicalPlugin plugin, BotanicalPluginContext context) {
        Label descriptionLabel = new Label(plugin.getDescription());
        Label statusLabel = new Label();
        TextArea outputArea = buildOutputArea();
        VBox chartContainer = new VBox();
        chartContainer.setFillWidth(true);

        Button actionButton = new Button(plugin.getActionLabel());
        actionButton.setOnAction(event -> executePlugin(plugin, context, outputArea, statusLabel, chartContainer));

        VBox root = new VBox(10, descriptionLabel, actionButton, statusLabel, outputArea, chartContainer);
        root.setPadding(new Insets(12));
        VBox.setVgrow(outputArea, Priority.ALWAYS);

        if (plugin.autoExecuteOnOpen()) {
            executePlugin(plugin, context, outputArea, statusLabel, chartContainer);
        }

        return root;
    }

    private void executePlugin(BotanicalPlugin plugin,
                               BotanicalPluginContext context,
                               TextArea outputArea,
                               Label statusLabel,
                               VBox chartContainer) {
        PluginExecutionResult result = plugin.execute(context);
        outputArea.setText(safe(result.contentText()));
        statusLabel.setText(safe(result.statusText()));
        renderChart(chartContainer, result.chartModel());
    }

    private void renderChart(VBox chartContainer, PluginChartModel chartModel) {
        chartContainer.getChildren().clear();
        if (chartModel == null || chartModel.entries().isEmpty()) {
            chartContainer.setManaged(false);
            chartContainer.setVisible(false);
            return;
        }

        chartContainer.setManaged(true);
        chartContainer.setVisible(true);
        chartContainer.getChildren().add(createChart(chartModel));
    }

    private Node createChart(PluginChartModel chartModel) {
        if (chartModel.type() == PluginChartType.PIE) {
            PieChart chart = new PieChart();
            chart.setTitle(safe(chartModel.title()));
            chart.setLegendVisible(true);
            chart.setLabelsVisible(true);
            chart.setPrefHeight(260);

            for (PluginChartEntry entry : chartModel.entries()) {
                chart.getData().add(new PieChart.Data(safe(entry.label()), entry.value()));
            }
            return chart;
        }

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(safe(chartModel.xAxisLabel()));

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(safe(chartModel.yAxisLabel()));

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(safe(chartModel.title()));
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(260);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (PluginChartEntry entry : chartModel.entries()) {
            series.getData().add(new XYChart.Data<>(safe(entry.label()), entry.value()));
        }
        chart.getData().add(series);
        return chart;
    }

    private TextArea buildOutputArea() {
        TextArea outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.setPrefRowCount(12);
        return outputArea;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
