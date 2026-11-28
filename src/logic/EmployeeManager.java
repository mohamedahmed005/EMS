package logic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.Department;
import model.Employee;

public class EmployeeManager {
    private static final String ADMIN_USERNAME ="admin" ;
    private static final String ADMIN_PASSWORD = "admin123" ;

    private List<Employee> employees;
    private List<Department> departments;
    private final FileHandler fileHandler;


    private final List<String> duplicateReports = new ArrayList<>();

    public EmployeeManager(FileHandler fileHandler) {
        if (fileHandler == null) {
            throw new IllegalArgumentException("FileHandler cannot be null");
        }
        this.fileHandler = fileHandler;
        this.employees = new ArrayList<>();
        this.departments = new ArrayList<>();
        loadAll();
    }


    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        return ADMIN_USERNAME.equals(username.trim()) && ADMIN_PASSWORD.equals(password);
    }


    public boolean addEmployee(Employee emp) {
        if (emp == null) {
            return false;
        }
        if (!isEmployeeIdUnique(emp.getEmployeeId())) {
            return false;
        }
        if (!isDepartmentRegistered(emp.getDepartment())) {
            return false;
        }
        employees.add(emp);
        if (!saveAll()) {
            employees.remove(emp); 
            return false;
        }
        return true;
    }


    public boolean updateEmployee(int id, Employee updatedEmp) {
        if (updatedEmp == null) {
            return false;
        }
        int index = indexOfEmployee(id);
        if (index == -1) {
            return false;
        }
        int newId = updatedEmp.getEmployeeId();

        if (newId != id && !isEmployeeIdUnique(newId)) {
            return false;
        }
        if (!isDepartmentRegistered(updatedEmp.getDepartment())) {
            return false;
        }
        Employee old = employees.set(index, updatedEmp);
        if (!saveAll()) {
            employees.set(index, old);
            return false;
        }
        return true;
    }


    public boolean deleteEmployee(int id) {
        int index = indexOfEmployee(id);
        if (index == -1) {
            return false;
        }
        Employee removed = employees.remove(index);
        if (!saveAll()) {
            employees.add(index, removed); 
            return false;
        }
        return true;
    }


    public Employee searchById(int id) {
        int index = indexOfEmployee(id);
        return index == -1 ? null : employees.get(index);
    }

  
    public List<Employee> searchByName(String name) {
        List<Employee> result = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            return result;
        }
        String query = name.trim().toLowerCase(Locale.ROOT);
        for (Employee e : employees) {
            if (e.getFullName().toLowerCase(Locale.ROOT).contains(query)) {
                result.add(e);
            }
        }
        return result;
    }


    public List<Employee> filterByDepartment(String deptName) {
        if (deptName == null || deptName.trim().isEmpty() || "All".equalsIgnoreCase(deptName.trim())) {
            return new ArrayList<>(employees);
        }
        List<Employee> result = new ArrayList<>();
        String query = deptName.trim();
        for (Employee e : employees) {
            if (e.getDepartment() != null
                    && e.getDepartment().getDepartmentName().equalsIgnoreCase(query)) {
                result.add(e);
            }
        }
        return result;
    }

  
    public boolean isEmployeeIdUnique(int id) {
        return id > 0 && indexOfEmployee(id) == -1;
    }

    public boolean addDepartment(Department dept) {
        if (dept == null) {
            return false;
        }
        if (!isDepartmentUnique(dept.getDepartmentId(), dept.getDepartmentName())) {
            return false;
        }
        departments.add(dept);
        if (!saveAll()) {
            departments.remove(dept); 
            return false;
        }
        return true;
    }


    public boolean removeDepartment(int departmentId) {
        int index = -1;
        for (int i = 0; i < departments.size(); i++) {
            if (departments.get(i).getDepartmentId() == departmentId) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            return false;
        }

        for (Employee e : employees) {
            if (e.getDepartment() != null && e.getDepartment().getDepartmentId() == departmentId) {
                return false;
            }
        }

        Department removed = departments.remove(index);
        if (!saveAll()) {
            departments.add(index, removed); 
            return false;
        }
        return true;
    }


    public boolean isDepartmentUnique(int id, String name) {
        if (id <= 0 || name == null || name.trim().isEmpty()) {
            return false;
        }
        String cleanName = name.trim();
        for (Department d : departments) {
            if (d.getDepartmentId() == id || d.getDepartmentName().equalsIgnoreCase(cleanName)) {
                return false;
            }
        }
        return true;
    }


    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees);
    }


    public List<Department> getAllDepartments() {
        return new ArrayList<>(departments);
    }


    public List<String> getDuplicateReports() {
        return new ArrayList<>(duplicateReports);
    }


    public boolean saveAll() {
        boolean deptsSaved = fileHandler.saveDepartments(departments);
        boolean empsSaved = fileHandler.saveEmployees(employees);
        return deptsSaved && empsSaved;
    }

    public void loadAll() {
        try {
            duplicateReports.clear();

            List<Department> loadedDepartments = fileHandler.loadDepartments();
            loadedDepartments = (loadedDepartments == null)
                    ? new ArrayList<>() : new ArrayList<>(loadedDepartments);


            boolean seeded = false;
            if (loadedDepartments.isEmpty()) {
                loadedDepartments.add(new Department(1, "IT"));
                loadedDepartments.add(new Department(2, "Human Resources"));
                loadedDepartments.add(new Department(3, "Finance"));
                loadedDepartments.add(new Department(4, "Marketing"));
                loadedDepartments.add(new Department(5, "Sales"));
                seeded = true;
            }

            List<Employee> loadedEmployees = fileHandler.loadEmployees(loadedDepartments);
            List<Employee> cleanEmployees = new ArrayList<>();
            Map<Integer, Employee> firstById = new HashMap<>();
            if (loadedEmployees != null) {
                for (Employee e : loadedEmployees) {
                    if (e == null) {
                        continue;
                    }
                    Employee first = firstById.get(e.getEmployeeId());
                    if (first == null) {
                        firstById.put(e.getEmployeeId(), e);
                        cleanEmployees.add(e);
                    } else {
                        
                        duplicateReports.add("ID " + e.getEmployeeId() + ": \"" + e.getFullName()
                                + "\" was removed (kept \"" + first.getFullName() + "\").");
                    }
                }
            }

            this.departments = loadedDepartments;
            this.employees = cleanEmployees;

            
            if (seeded || !duplicateReports.isEmpty()) {
                saveAll();
            }
        } catch (Exception e) {
            
            System.err.println("Error loading data: " + e.getMessage());
        }
    }

    

    private int indexOfEmployee(int id) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeId() == id) {
                return i;
            }
        }
        return -1;
    }

   
    private boolean isDepartmentRegistered(Department dept) {
        if (dept == null) {
            return false;
        }
        for (Department d : departments) {
            if (d.getDepartmentId() == dept.getDepartmentId()) {
                return true;
            }
        }
        return false;
    }
}