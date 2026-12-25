package com.chris.christianegbo.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.chris.christianegbo.model.Department;
import com.chris.christianegbo.model.Employee;
import com.chris.christianegbo.repository.DepartmentRepository;
import com.chris.christianegbo.repository.EmployeeRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping ("/employees")
public class EmploymentController {

    private final EmployeeRepository employeeRepo;
    private final DepartmentRepository departmentRepo;

    public EmploymentController(EmployeeRepository employeeRepo, DepartmentRepository departmentRepo) {
        this.employeeRepo = employeeRepo;
        this.departmentRepo = departmentRepo;
    }

    // Home Page: List all Employees & Departments
    @GetMapping
    public String index(Model model) {
        model.addAttribute("employees", employeeRepo.findAll());
        model.addAttribute("departments", departmentRepo.findAll());
        model.addAttribute("newDepartment", new Department());
        return "employment/employee-view";
    }

    // Create a new Department

    // Delete a Department
    @GetMapping("/departments/delete/{id}")
    public String deleteDepartment(@PathVariable Long id) {
        departmentRepo.deleteById(id);
        return "redirect:/employees";
    }

    // Show Add Employee Form
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("departments", departmentRepo.findAll());
        model.addAttribute("pageTitle", "Add New Employee");
        return "employment/employee-form";
    }

    // Show Edit Employee Form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Employee ID: " + id));
        model.addAttribute("employee", employee);
        model.addAttribute("departments", departmentRepo.findAll());
        model.addAttribute("pageTitle", "Edit Employee");
        return "employment/employee-form";
    }


    // View Single Employee Details
    @GetMapping("/view/{id}")
    public String viewEmployee(@PathVariable Long id, Model model) {
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + id));
        model.addAttribute("employee", employee);
        return "employment/employeedetails";
    }

    // Delete Employee
    @GetMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        employeeRepo.deleteById(id);
        return "redirect:/employees";
    }

    // View Single Department & Its Employees
    @GetMapping("/departments/view/{id}")
    public String viewDepartment(@PathVariable Long id, Model model) {
        Department department = departmentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + id));
        model.addAttribute("department", department);
        return "employment/department-view";
    }

    // Show Edit Department Form
    @GetMapping("/departments/edit/{id}")
    public String showEditDepartmentForm(@PathVariable Long id, Model model) {
        Department department = departmentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Department ID: " + id));
        model.addAttribute("department", department);
        return "employment/department-form";
    }

    // Create New Department (from index.html)
    @PostMapping("/departments/save")
    public String createDepartment(@Valid @ModelAttribute("newDepartment") Department department,
            BindingResult result,
            Model model) {
        if (department.getName() != null && departmentRepo.existsByNameIgnoreCase(department.getName().trim())) {
            result.rejectValue("name", "error.department", "A department with this name already exists.");
        }

        if (result.hasErrors()) {
            model.addAttribute("employees", employeeRepo.findAll());
            model.addAttribute("departments", departmentRepo.findAll());
            return "employment/employee-view";
        }

        department.setName(department.getName().trim());
        departmentRepo.save(department);
        return "redirect:/employees";
    }

    // Update Existing Department (from department-form.html)
    @PostMapping("/departments/update")
    public String updateDepartment(@Valid @ModelAttribute("department") Department department,
            BindingResult result) {
        if (department.getName() != null &&
                departmentRepo.existsByNameIgnoreCaseAndIdNot(department.getName().trim(), department.getId())) {
            result.rejectValue("name", "error.department", "A department with this name already exists.");
        }

        if (result.hasErrors()) {
            return "employment/department-form";
        }

        department.setName(department.getName().trim());
        departmentRepo.save(department);
        return "redirect:/employees";
    }


    /* Save or Update Employee with Validation & Duplicate Check */

    @PostMapping("/save")
    public String saveEmployee(@Valid @ModelAttribute("employee") Employee employee,
            BindingResult result,
            Model model) {
        if (employee.getEmail() != null) {
            boolean duplicate = (employee.getId() == null)
                    ? employeeRepo.existsByEmailIgnoreCase(employee.getEmail().trim())
                    : employeeRepo.existsByEmailIgnoreCaseAndIdNot(employee.getEmail().trim(), employee.getId());

            if (duplicate) {
                result.rejectValue("email", "error.employee",
                        "This email address is already registered to another employee.");
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("departments", departmentRepo.findAll());
            model.addAttribute("pageTitle", employee.getId() == null ? "Add New Employee" : "Edit Employee");
            return "employment/employee-form";
        }

        employee.setEmail(employee.getEmail().trim());
        employeeRepo.save(employee);
        return "redirect:/employees";
    }

}
