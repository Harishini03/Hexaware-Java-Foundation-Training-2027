package dao;

import entity.Department;
import util.DBConnection;
import util.ValidationUtil;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class DepartmentService implements IDepartmentService {
    private static Connection connection;
    private final DatabaseContext dbContext;

    public DepartmentService() {
        try {
            connection = DBConnection.getConnection();
            this.dbContext = new DatabaseContext(connection);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to establish database connection in DepartmentService.", e);
        }
    }

    public DepartmentService(Connection conn) {
        connection = conn;
        this.dbContext = new DatabaseContext(conn);
    }

    public DepartmentService(DatabaseContext dbContext) {
        this.dbContext = dbContext;
    }

    private Department mapRow(ResultSet rs) throws SQLException {
        return new Department(
                rs.getInt("DepartmentID"),
                rs.getString("DepartmentName"),
                rs.getInt("PlantID"));
    }

    @Override
    public Department getDepartmentById(int departmentId) {
        ValidationUtil.requirePositiveId(departmentId, "Department ID");
        String sql = "SELECT DepartmentID, DepartmentName, PlantID FROM Department WHERE DepartmentID = ?";
        try {
            return dbContext.executeQuerySingle(sql, this::mapRow, departmentId);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve department ID " + departmentId, e);
        }
    }

    @Override
    public List<Department> getAllDepartments() {
        String sql = "SELECT DepartmentID, DepartmentName, PlantID FROM Department ORDER BY DepartmentID";
        try {
            return dbContext.executeQuery(sql, this::mapRow);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve departments.", e);
        }
    }

    @Override
    public boolean addDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null.");
        }
        ValidationUtil.requireNonBlank(department.getDepartmentName(), "Department name");
        ValidationUtil.requirePositiveId(department.getPlantId(), "Plant ID");
        String sql = "INSERT INTO Department (DepartmentName, PlantID) VALUES (?, ?)";
        try {
            int generatedId = dbContext.executeInsertAndReturnKey(
                    sql, department.getDepartmentName().trim(), department.getPlantId());
            if (generatedId > 0) {
                department.setDepartmentId(generatedId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to add department: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null.");
        }
        ValidationUtil.requirePositiveId(department.getDepartmentId(), "Department ID");
        ValidationUtil.requireNonBlank(department.getDepartmentName(), "Department name");
        ValidationUtil.requirePositiveId(department.getPlantId(), "Plant ID");
        String sql = "UPDATE Department SET DepartmentName = ?, PlantID = ? WHERE DepartmentID = ?";
        try {
            return dbContext.executeUpdate(
                    sql,
                    department.getDepartmentName().trim(),
                    department.getPlantId(),
                    department.getDepartmentId()) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update department: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteDepartment(int departmentId) {
        ValidationUtil.requirePositiveId(departmentId, "Department ID");
        String sql = "DELETE FROM Department WHERE DepartmentID = ?";
        try {
            return dbContext.executeUpdate(sql, departmentId) > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete department ID " + departmentId, e);
        }
    }

    @Override
    public int getDepartmentHeadcount(int departmentId) {
        ValidationUtil.requirePositiveId(departmentId, "Department ID");
        String sql = "SELECT COUNT(*) AS Headcount FROM Employee WHERE DepartmentID = ?";
        try {
            Integer count = dbContext.executeQuerySingle(sql, rs -> rs.getInt("Headcount"), departmentId);
            return count != null ? count : 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to count headcount for department ID " + departmentId, e);
        }
    }
}
