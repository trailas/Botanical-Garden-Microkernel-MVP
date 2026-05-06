package contract.dto;

import java.util.List;

public record PlantDto(
        int id,
        String name,
        String species,
        String typeName,
        boolean carnivorous,
        String description,
        List<String> imagePaths
) {
    public PlantDto {
        imagePaths = List.copyOf(imagePaths);
    }
}
