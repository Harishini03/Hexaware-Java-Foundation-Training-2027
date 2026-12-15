package dao;

import entity.Department;
import java.util.List;

public interface IDepartmentService {
    Department getDepartmentById(int departmentId);

    List<Department> getAllDepartments();

    boolean addDepartment(Department department);

    boolean updateDepartment(Department department);

    boolean deleteDepartment(int departmentId);

    int getDepartmentHeadcount(int departmentId);
}
