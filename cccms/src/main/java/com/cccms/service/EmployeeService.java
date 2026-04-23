package com.cccms.service;

import com.cccms.dto.EmployeeRequest;
import com.cccms.model.AppUser;
import com.cccms.model.Branch;
import com.cccms.model.Employee;
import com.cccms.model.Role;
import com.cccms.repository.EmployeeRepository;
import com.cccms.repository.RoleRepository;
import com.cccms.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final BranchService branchService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Employee addEmployee(EmployeeRequest request) {
        Branch branch = branchService.getBranchById(request.getBranchId());
        String employeeCode = "EMP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Employee employee = Employee.builder()
                .name(request.getName())
                .address(request.getAddress())
                .phoneNumber(request.getPhoneNumber())
                .employeeCode(employeeCode)
                .position(request.getPosition())
                .branch(branch)
                .basicPay(request.getBasicPay())
                .houseRentAllowance(request.getHouseRentAllowance())
                .dearnessAllowance(request.getDearnessAllowance())
                .travelAllowance(request.getTravelAllowance())
                .medicalAllowance(request.getMedicalAllowance())
                .bankAccountNumber(request.getBankAccountNumber())
                .bankName(request.getBankName())
                .ifscCode(request.getIfscCode())
                .isActive(true)
                .build();

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee addEmployeeWithUser(EmployeeRequest request, String username, String password, String roleName) {
        // Check if username already exists
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Create employee
        Employee employee = addEmployee(request);

        // Create user account for this employee
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);

        // Assign role based on position
        Set<Role> roles = new HashSet<>();
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(Role.builder().name(roleName).build()));
        roles.add(role);

        // Add ROLE_USER by default if not already present
        if (!role.getName().equals("ROLE_USER")) {
            roleRepository.findByName("ROLE_USER").ifPresent(roles::add);
        }

        user.setRoles(roles);
        AppUser savedUser = userRepository.save(user);

        // Link employee to user
        employee.setUser(savedUser);
        return employeeRepository.save(employee);
    }

    public Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));
    }

    public Employee getByEmployeeCode(String code) {
        return employeeRepository.findByEmployeeCode(code)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + code));
    }

    public List<Employee> getEmployeesByBranch(Long branchId) {
        return employeeRepository.findByBranchIdAndIsActiveTrue(branchId);
    }

    public List<Employee> getAllActiveEmployees() {
        return employeeRepository.findByIsActiveTrue();
    }

    @Transactional
    public Employee updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = getEmployee(id);
        Branch branch = branchService.getBranchById(request.getBranchId());

        employee.setName(request.getName());
        employee.setAddress(request.getAddress());
        employee.setPhoneNumber(request.getPhoneNumber());
        employee.setPosition(request.getPosition());
        employee.setBranch(branch);
        employee.setBasicPay(request.getBasicPay());
        employee.setHouseRentAllowance(request.getHouseRentAllowance());
        employee.setDearnessAllowance(request.getDearnessAllowance());
        employee.setTravelAllowance(request.getTravelAllowance());
        employee.setMedicalAllowance(request.getMedicalAllowance());
        employee.setBankAccountNumber(request.getBankAccountNumber());
        employee.setBankName(request.getBankName());
        employee.setIfscCode(request.getIfscCode());

        return employeeRepository.save(employee);
    }

    @Transactional
    public void deactivateEmployee(Long id) {
        Employee employee = getEmployee(id);
        employee.setIsActive(false);
        employeeRepository.save(employee);

        // Disable associated user account
        if (employee.getUser() != null) {
            employee.getUser().setEnabled(false);
            userRepository.save(employee.getUser());
        }
    }

    @Transactional
    public void assignRoleToEmployee(Long employeeId, String roleName) {
        Employee employee = getEmployee(employeeId);
        
        if (employee.getUser() == null) {
            throw new IllegalArgumentException("Employee has no associated user account");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new EntityNotFoundException("Role not found: " + roleName));

        employee.getUser().getRoles().add(role);
        userRepository.save(employee.getUser());
    }

    @Transactional
    public void removeRoleFromEmployee(Long employeeId, String roleName) {
        Employee employee = getEmployee(employeeId);
        
        if (employee.getUser() == null) {
            throw new IllegalArgumentException("Employee has no associated user account");
        }

        employee.getUser().getRoles().removeIf(r -> r.getName().equals(roleName));
        userRepository.save(employee.getUser());
    }
}
