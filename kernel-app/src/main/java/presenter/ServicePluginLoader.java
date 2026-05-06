package presenter;

import contract.BotanicalPlugin;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;

public class ServicePluginLoader implements PluginLoader {
    private static final String JAR_EXTENSION = ".jar";
    private static final Path SERVICE_DESCRIPTOR = Path.of("META-INF", "services", BotanicalPlugin.class.getName());
    private final List<URLClassLoader> externalClassLoaders = new ArrayList<>();

    @Override
    public List<BotanicalPlugin> loadPlugins(Path pluginsDirectory) {
        Map<String, BotanicalPlugin> pluginsById = new LinkedHashMap<>();
        registerExternalPlugins(pluginsDirectory, pluginsById);
        if (pluginsById.isEmpty()) {
            registerDevelopmentPlugins(pluginsDirectory.getParent(), pluginsById);
        }

        return pluginsById.values().stream()
                .sorted(Comparator.comparingInt(BotanicalPlugin::getOrder)
                        .thenComparing(BotanicalPlugin::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private void registerExternalPlugins(Path pluginsDirectory, Map<String, BotanicalPlugin> pluginsById) {
        if (!Files.isDirectory(pluginsDirectory)) {
            return;
        }

        try (var paths = Files.list(pluginsDirectory)) {
            List<Path> jars = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(JAR_EXTENSION))
                    .toList();

            for (Path jar : jars) {
                URLClassLoader classLoader = new URLClassLoader(
                        new URL[]{jar.toUri().toURL()},
                        BotanicalPlugin.class.getClassLoader()
                );
                externalClassLoaders.add(classLoader);
                registerPlugins(ServiceLoader.load(BotanicalPlugin.class, classLoader), pluginsById);
            }
        } catch (IOException exception) {
            throw new RuntimeException("Nu s-au putut incarca plug-in-urile externe.", exception);
        }
    }

    private void registerDevelopmentPlugins(Path projectRoot, Map<String, BotanicalPlugin> pluginsById) {
        if (projectRoot == null || !Files.isDirectory(projectRoot)) {
            return;
        }

        try {
            for (Path candidate : discoverDevelopmentCandidates(projectRoot)) {
                URLClassLoader classLoader = new URLClassLoader(
                        new URL[]{candidate.toUri().toURL()},
                        BotanicalPlugin.class.getClassLoader()
                );
                externalClassLoaders.add(classLoader);
                registerPlugins(ServiceLoader.load(BotanicalPlugin.class, classLoader), pluginsById);
            }
        } catch (IOException exception) {
            throw new RuntimeException("Nu s-au putut incarca plug-in-urile din mediul de dezvoltare.", exception);
        }
    }

    private List<Path> discoverDevelopmentCandidates(Path projectRoot) throws IOException {
        Map<Path, Boolean> candidates = new LinkedHashMap<>();

        try (var paths = Files.list(projectRoot)) {
            List<Path> moduleDirectories = paths
                    .filter(Files::isDirectory)
                    .filter(path -> !path.getFileName().toString().startsWith("."))
                    .toList();

            for (Path moduleDirectory : moduleDirectories) {
                for (Path candidate : developmentCandidates(projectRoot, moduleDirectory)) {
                    if (isPluginClassesDirectory(candidate)) {
                        candidates.putIfAbsent(candidate, Boolean.TRUE);
                    }
                }
            }
        }

        return new ArrayList<>(candidates.keySet());
    }

    private List<Path> developmentCandidates(Path projectRoot, Path moduleDirectory) {
        String moduleName = moduleDirectory.getFileName().toString();
        return List.of(
                moduleDirectory.resolve("target").resolve("classes"),
                projectRoot.resolve("out").resolve("production").resolve(moduleName),
                moduleDirectory.resolve("out").resolve("production").resolve(moduleName)
        );
    }

    private boolean isPluginClassesDirectory(Path candidate) {
        return Files.isDirectory(candidate) && Files.isRegularFile(candidate.resolve(SERVICE_DESCRIPTOR));
    }

    private void registerPlugins(ServiceLoader<BotanicalPlugin> serviceLoader,
                                 Map<String, BotanicalPlugin> pluginsById) {
        for (BotanicalPlugin plugin : serviceLoader) {
            if (plugin == null || plugin.getId() == null || plugin.getId().isBlank()) {
                continue;
            }
            pluginsById.putIfAbsent(plugin.getId(), plugin);
        }
    }
}
