package presenter;

import contract.BotanicalPlugin;
import contract.BotanicalPluginContext;
import contract.PluginCategory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MainPresenter {
    private final PluginLoader pluginLoader;
    private final BotanicalPluginContext context;
    private final Path pluginsDirectory;
    private final List<BotanicalPlugin> exportPlugins = new ArrayList<>();
    private final List<BotanicalPlugin> statisticPlugins = new ArrayList<>();
    private String statusMessage = "";

    public MainPresenter(PluginLoader pluginLoader,
                         BotanicalPluginContext context,
                         Path pluginsDirectory) {
        this.pluginLoader = pluginLoader;
        this.context = context;
        this.pluginsDirectory = pluginsDirectory;
    }

    public List<PluginViewItem> loadPluginTabs() {
        try {
            identifyPlugins();

            List<PluginViewItem> pluginViews = new ArrayList<>();
            pluginViews.addAll(toPluginViewItems(exportPlugins));
            pluginViews.addAll(toPluginViewItems(statisticPlugins));
            statusMessage = buildStatusMessage();
            return pluginViews;
        } catch (RuntimeException exception) {
            statusMessage = exception.getMessage();
            return List.of();
        }
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    private void identifyPlugins() {
        exportPlugins.clear();
        statisticPlugins.clear();

        for (BotanicalPlugin plugin : pluginLoader.loadPlugins(pluginsDirectory)) {
            if (plugin.getCategory() == PluginCategory.EXPORT) {
                exportPlugins.add(plugin);
            } else if (plugin.getCategory() == PluginCategory.STATISTICS) {
                statisticPlugins.add(plugin);
            }
        }
    }

    private List<PluginViewItem> toPluginViewItems(List<BotanicalPlugin> plugins) {
        List<PluginViewItem> pluginViews = new ArrayList<>();
        for (BotanicalPlugin plugin : plugins) {
            pluginViews.add(new PluginViewItem(plugin.getDisplayName(), plugin));
        }
        return pluginViews;
    }

    private String buildStatusMessage() {
        if (exportPlugins.isEmpty() && statisticPlugins.isEmpty()) {
            return "Nu a fost gasit niciun plug-in in folderul: " + pluginsDirectory.toAbsolutePath();
        }
        return "Plug-inuri incarcate: export=" + exportPlugins.size()
                + ", statistici=" + statisticPlugins.size();
    }
}
