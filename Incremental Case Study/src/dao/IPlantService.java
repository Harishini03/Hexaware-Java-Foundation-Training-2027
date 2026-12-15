package dao;

import entity.Plant;
import java.util.List;

public interface IPlantService {
    Plant getPlantById(int plantId);

    List<Plant> getAllPlants();

    boolean addPlant(Plant plant);

    boolean updatePlant(Plant plant);

    boolean deletePlant(int plantId);
}
