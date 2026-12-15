package entity;

import java.util.Objects;

public class Plant {
    private int plantId;
    private String plantName;
    private String city;

    public Plant() {
    }

    public Plant(int plantId, String plantName, String city) {
        this.plantId = plantId;
        this.plantName = plantName;
        this.city = city;
    }

    public Plant(String plantName, String city) {
        this(0, plantName, city);
    }

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public String getPlantName() {
        return plantName;
    }

    public void setPlantName(String plantName) {
        this.plantName = plantName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return "Plant{plantId=" + plantId + ", plantName='" + plantName + "', city='" + city + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Plant other)) return false;
        return plantId == other.plantId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(plantId);
    }
}
