package dao;

import entity.Plant;
import util.DBConnection;
import util.ValidationUtil;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PlantService implements IPlantService {
    private static Connection connection;
    private final DatabaseContext dbContext;

    public PlantService() {
        try {
            connection = DBConnection.getConnection();
            this.dbContext = new DatabaseContext(connection);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to establish database connection in PlantService.", e);
        }
    }

    public PlantService(Connection conn) {
        connection = conn;
        this.dbContext = new DatabaseContext(conn);
    }

    public PlantService(DatabaseContext dbContext) {
        this.dbContext = dbContext;
    }

    private Plant mapRow(ResultSet rs) throws SQLException {
        return new Plant(
                rs.getInt("PlantID"),
                rs.getString("PlantName"),
                rs.getString("City"));
    }

    @Override
    public Plant getPlantById(int plantId) {
        ValidationUtil.requirePositiveId(plantId, "Plant ID");
        String sql = "SELECT PlantID, PlantName, City FROM Plant WHERE PlantID = ?";
        try {
            return dbContext.executeQuerySingle(sql, this::mapRow, plantId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve plant ID " + plantId, e);
        }
    }

    @Override
    public List<Plant> getAllPlants() {
        String sql = "SELECT PlantID, PlantName, City FROM Plant ORDER BY PlantID";
        try {
            return dbContext.executeQuery(sql, this::mapRow);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve plants.", e);
        }
    }

    @Override
    public boolean addPlant(Plant plant) {
        if (plant == null) {
            throw new IllegalArgumentException("Plant cannot be null.");
        }
        ValidationUtil.requireNonBlank(plant.getPlantName(), "Plant name");
        ValidationUtil.requireNonBlank(plant.getCity(), "City");
        String sql = "INSERT INTO Plant (PlantName, City) VALUES (?, ?)";
        try {
            int generatedId = dbContext.executeInsertAndReturnKey(
                    sql, plant.getPlantName().trim(), plant.getCity().trim());
            if (generatedId > 0) {
                plant.setPlantId(generatedId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to add plant: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updatePlant(Plant plant) {
        if (plant == null) {
            throw new IllegalArgumentException("Plant cannot be null.");
        }
        ValidationUtil.requirePositiveId(plant.getPlantId(), "Plant ID");
        ValidationUtil.requireNonBlank(plant.getPlantName(), "Plant name");
        ValidationUtil.requireNonBlank(plant.getCity(), "City");
        String sql = "UPDATE Plant SET PlantName = ?, City = ? WHERE PlantID = ?";
        try {
            return dbContext.executeUpdate(
                    sql, plant.getPlantName().trim(), plant.getCity().trim(), plant.getPlantId()) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update plant: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deletePlant(int plantId) {
        ValidationUtil.requirePositiveId(plantId, "Plant ID");
        String sql = "DELETE FROM Plant WHERE PlantID = ?";
        try {
            return dbContext.executeUpdate(sql, plantId) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete plant ID " + plantId, e);
        }
    }
}
