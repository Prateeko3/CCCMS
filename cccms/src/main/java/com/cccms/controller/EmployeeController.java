package com.cccms.controller;

import com.cccms.dto.EmployeeRequest;
import com.cccms.model.Employee;
import com.cccms.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * Add employee with role-based hierarchy validation
     * ADMIN can create: MANAGERS
     * MANAGER can create: CLERKS, DRIVERS
     * CLERK can create: DRIVERS
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CLERK')")
    public ResponseEntity<?> addEmployee(@Valid @RequestBody EmployeeRequest request,
                                         Authentication authentication) {
        try {
            // Validate role hierarchy - who can create what
            String position = request.getPosition().toUpperCase();
            boolean isAdmin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(auth -> auth.equals("ROLE_ADMIN"));
            boolean isManager = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(auth -> auth.equals("ROLE_MANAGER"));
            boolean isClerk = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(auth -> auth.equals("ROLE_CLERK"));

            // Validate role creation hierarchy
            if (position.equals("MANAGER") && !isAdmin) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Only ADMIN can create MANAGER employees"));
            }

            if (position.equals("CLERK") && !isAdmin && !isManager) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Only ADMIN or MANAGER can create CLERK employees"));
            }

            if (position.equals("DRIVER") && !isClerk && !isManager && !isAdmin) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Insufficient permission to create DRIVER employees"));
            }

            // Generate default credentials
            String username = request.getName().toLowerCase().replaceAll("\\s+", ".") + "." + UUID.randomUUID().toString().substring(0, 4);
            String password = UUID.randomUUID().toString().substring(0, 8);
            String roleName = "ROLE_" + position;

            // Create employee with user and role assignment
            Employee employee = employeeService.addEmployeeWithUser(request, username, password, roleName);

            // Return success response with credentials (for admin to share with employee)
            Map<String, Object> response = new HashMap<>();
            response.put("employee", employee);
            response.put("credentials", Map.of(
                    "username", username,
                    "password", password,
                    "message", "Please share these credentials with the employee. They should change password on first login."
            ));

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error creating employee: " + e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CLERK')")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllActiveEmployees());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CLERK')")
    public ResponseEntity<Employee> getEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployee(id));
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CLERK')")
    public ResponseEntity<Employee> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(employeeService.getByEmployeeCode(code));
    }

    @GetMapping("/branch/{branchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CLERK')")
    public ResponseEntity<List<Employee>> getByBranch(@PathVariable Long branchId) {
        return ResponseEntity.ok(employeeService.getEmployeesByBranch(branchId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Long id,
                                                     @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateEmployee(@PathVariable Long id) {
        employeeService.deactivateEmployee(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Assign or change role for an existing employee
     */
    @PostMapping("/{id}/assign-role/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignRoleToEmployee(@PathVariable Long id, @PathVariable String roleName) {
        try {
            employeeService.assignRoleToEmployee(id, "ROLE_" + roleName.toUpperCase());
            return ResponseEntity.ok(Map.of("message", "Role assigned successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Remove role from an existing employee
     */
    @PostMapping("/{id}/remove-role/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeRoleFromEmployee(@PathVariable Long id, @PathVariable String roleName) {
        try {
            employeeService.removeRoleFromEmployee(id, "ROLE_" + roleName.toUpperCase());
            return ResponseEntity.ok(Map.of("message", "Role removed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
