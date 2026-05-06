package model;

import java.util.ArrayList;
import java.util.List;

public class Plant {
    private int id;
    private String name;
    private String species;
    private boolean carnivorous;
    private String description;
    private PlantType type;
    private List<PlantImage> images = new ArrayList<>();

    public Plant() {
    }

    public Plant(int id, String name, String species, boolean carnivorous, String description, PlantType type) {
        this.id = id;
        this.name = name;
        this.species = species;
        this.carnivorous = carnivorous;
        this.description = description;
        this.type = type;
    }

    public Plant(String name, String species, boolean carnivorous, String description, PlantType type) {
        this.name = name;
        this.species = species;
        this.carnivorous = carnivorous;
        this.description = description;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public boolean isCarnivorous() {
        return carnivorous;
    }

    public void setCarnivorous(boolean carnivorous) {
        this.carnivorous = carnivorous;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public PlantType getType() {
        return type;
    }

    public void setType(PlantType type) {
        this.type = type;
    }

    public List<PlantImage> getImages() {
        return images;
    }

    public void setImages(List<PlantImage> images) {
        this.images = images;
    }

    public String getImagePathsAsText() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < images.size(); i++) {
            builder.append(images.get(i).getPath());
            if (i < images.size() - 1) {
                builder.append(", ");
            }
        }
        return builder.toString();
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Plant other = (Plant) obj;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

}
