# Botanical Garden Management System

Java desktop application built for a Software Design assignment.

The project combines:
- `MVP` for the core application
- `Microkernel` for runtime plug-in discovery
- `SQLite` for persistence
- `JavaFX` for the UI

## Project Structure

The repository is organized as a multi-module Maven project:

- `kernel-app`
  The central application. This is the only module that contains JavaFX UI code.
- `plugin-contracts`
  Shared contracts and DTOs used by the kernel and by external plug-ins.
- `export-csv-plugin`
  CSV export plug-in.
- `export-json-plugin`
  JSON export plug-in.
- `statistics-type-plugin`
  Plant statistics grouped by type.
- `statistics-zone-plugin`
  Plant instance statistics grouped by zone.
- `statistics-carnivorous-plugin`
  Carnivorous vs non-carnivorous statistics.

## Architectural Notes

### Core MVP

The core application keeps the original MVP split:

- `view`
- `presenter`
- `model`

JavaFX imports are intentionally restricted to:

- `kernel-app/src/main/java/view`

Everything outside `view` is UI-agnostic.

### Microkernel

Plug-ins are discovered through Java `ServiceLoader` using:

- `META-INF/services/contract.BotanicalPlugin`

The kernel does **not** hardcode plug-in module names anymore.
At runtime it:

1. loads every `.jar` found in the `plugins` folder
2. if no external jars are found, it scans development output directories automatically
3. registers only modules that expose a valid `contract.BotanicalPlugin` service descriptor

This means:

- if you add a new plug-in jar, it appears automatically
- if you remove a plug-in jar, it disappears automatically
- the same behavior also works in development builds

### Plug-in Boundaries

Plug-ins do not import JavaFX.

They only provide:

- metadata
- business behavior
- DTO-based execution results

The UI for rendering plug-in tabs is built centrally inside:

- `kernel-app/src/main/java/view/PluginPaneFactory.java`

## Features

### Core

- plant management
- plant filtering by type, species, and carnivorous flag
- plant instance management
- plant instance search by species
- SQLite-backed persistence

### Plug-ins

- CSV export
- JSON export
- plant statistics by type
- plant instance statistics by zone
- carnivorous plant statistics

## How to Run

### Option 1: PowerShell helper

From the project root:

```powershell
.\run.ps1
```

This script:

- builds the Maven modules
- copies plug-in jars to the `plugins` folder
- starts the JavaFX application

### Option 2: Manual Maven commands

From the project root:

```powershell
mvn package
powershell -ExecutionPolicy Bypass -File .\sync-plugins.ps1
mvn -f .\kernel-app\pom.xml javafx:run
```

### Option 3: Run from IntelliJ IDEA

Create an `Application` run configuration with:

- `Main class`: `view.MainApp`
- `Use classpath of module`: `kernel-app`
- `Working directory`: project root

When running from IntelliJ, the kernel can load plug-ins either:

- from `plugins/*.jar`
- or directly from development output folders if jars are not present

## Generated Runtime Artifacts

The application may create:

- `plugins/`
- `exports/`
- `botanical_garden.db`

## What Interviewers Should Look At

If you are reviewing this repository for design quality, the most relevant files are:

- `kernel-app/src/main/java/view/MainApp.java`
- `kernel-app/src/main/java/presenter/MainPresenter.java`
- `kernel-app/src/main/java/presenter/ServicePluginLoader.java`
- `kernel-app/src/main/java/view/PluginPaneFactory.java`
- `plugin-contracts/src/main/java/contract/BotanicalPlugin.java`
- `plugin-contracts/src/main/java/contract/BotanicalPluginContext.java`

These files show:

- the MVP core
- the microkernel plug-in boundary
- dynamic plug-in discovery
- separation between UI code and plug-in logic

## Build Status

The project builds successfully with:

```powershell
mvn package
```
