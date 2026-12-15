package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Department {
    private int departmentId;
    private String departmentName;
    private int plantId;
    private Plant plant;
    private List<Employee> employees = new ArrayList<>();

    public Department() {
    }

    public Department(int departmentId, String departmentName, int plantId) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.plantId = plantId;
    }

    public Department(int departmentId, String departmentName, Plant plant) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        setPlant(plant);
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public Plant getPlant() {
        return plant;
    }

    public void setPlant(Plant plant) {
        this.plant = plant;
        if (plant != null) {
            this.plantId = plant.getPlantId();
        }
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public void setEmployees(List<Employee> employees) {
        this.employees = employees != null ? new ArrayList<>(employees) : new ArrayList<>();
    }

    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        if (!employees.contains(employee)) {
            employees.add(employee);
            employee.setDepartmentId(this.departmentId);
            employee.setDepartment(this);
        }
    }

    public int headcount() {
        return employees.size();
    }

    @Override
    public String toString() {
        return "Department{departmentId=" + departmentId
                + ", departmentName='" + departmentName + '\''
                + ", plantId=" + plantId
                + ", headcount=" + headcount() + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department other)) return false;
        return departmentId == other.departmentId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentId);
    }
}
