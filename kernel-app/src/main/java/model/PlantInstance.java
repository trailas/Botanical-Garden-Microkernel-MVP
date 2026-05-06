package model;

public class PlantInstance {
    private int id;
    private Plant plant;
    private Zone zone;
    private int age;
    private double heightCm;
    private String healthStatus;
    private String imagePath;

    public PlantInstance() {
    }

    public PlantInstance(int id, Plant plant, Zone zone, int age, double heightCm, String healthStatus, String imagePath) {
        this.id = id;
        this.plant = plant;
        this.zone = zone;
        this.age = age;
        this.heightCm = heightCm;
        this.healthStatus = healthStatus;
        this.imagePath = imagePath;
    }

    public PlantInstance(Plant plant, Zone zone, int age, double heightCm, String healthStatus, String imagePath) {
        this.plant = plant;
        this.zone = zone;
        this.age = age;
        this.heightCm = heightCm;
        this.healthStatus = healthStatus;
        this.imagePath = imagePath;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Plant getPlant() {
        return plant;
    }

    public void setPlant(Plant plant) {
        this.plant = plant;
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(double heightCm) {
        this.heightCm = heightCm;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
