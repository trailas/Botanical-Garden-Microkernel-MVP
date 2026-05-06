$pluginTargets = @(
    "export-csv-plugin\target\export-csv-plugin-1.0-SNAPSHOT.jar",
    "export-json-plugin\target\export-json-plugin-1.0-SNAPSHOT.jar",
    "statistics-type-plugin\target\statistics-type-plugin-1.0-SNAPSHOT.jar",
    "statistics-zone-plugin\target\statistics-zone-plugin-1.0-SNAPSHOT.jar",
    "statistics-carnivorous-plugin\target\statistics-carnivorous-plugin-1.0-SNAPSHOT.jar"
)

New-Item -ItemType Directory -Force -Path "plugins" | Out-Null

foreach ($pluginTarget in $pluginTargets) {
    Copy-Item -Force $pluginTarget "plugins"
}

Write-Host "Plugin jars synchronized to:"
Write-Host " - plugins"
Get-ChildItem "plugins" | Select-Object Name, Length
