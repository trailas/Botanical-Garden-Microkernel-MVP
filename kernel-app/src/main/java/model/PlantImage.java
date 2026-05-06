package model;

public class PlantImage {
    private int id;
    private int plantId;
    private String path;

    public PlantImage() {
    }

    public PlantImage(int id, int plantId, String path) {
        this.id = id;
        this.plantId = plantId;
        this.path = path;
    }

    public PlantImage(int plantId, String path) {
        this.plantId = plantId;
        this.path = path;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
