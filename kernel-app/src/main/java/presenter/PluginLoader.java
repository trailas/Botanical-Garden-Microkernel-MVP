package presenter;

import contract.BotanicalPlugin;

import java.nio.file.Path;
import java.util.List;

public interface PluginLoader {
    List<BotanicalPlugin> loadPlugins(Path pluginsDirectory);
}
