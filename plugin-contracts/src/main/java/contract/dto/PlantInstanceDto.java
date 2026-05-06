package contract.dto;

public record PlantInstanceDto(
        int id,
        String plantName,
        String plantSpecies,
        String zoneName,
        int age,
        double heightCm,
        String healthStatus,
        String imagePath
) {
}
