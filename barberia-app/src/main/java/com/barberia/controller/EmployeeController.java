package com.barberia.controller;

import com.barberia.config.TenantContext;
import com.barberia.entity.Employee;
import com.barberia.service.AvailabilityService;
import com.barberia.service.EmployeeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final AvailabilityService availabilityService;

    public EmployeeController(EmployeeService employeeService, AvailabilityService availabilityService) {
        this.employeeService = employeeService;
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public ResponseEntity<List<Employee>> getAll() {
        return ResponseEntity.ok(employeeService.getAll(TenantContext.getBarbershopId()));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Employee>> getActive() {
        return ResponseEntity.ok(employeeService.getActive(TenantContext.getBarbershopId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getById(id, TenantContext.getBarbershopId()));
    }

    @PostMapping
    public ResponseEntity<Employee> create(@RequestBody Employee employee) {
        return ResponseEntity.status(201).body(employeeService.create(employee, TenantContext.getBarbershopId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employee> update(@PathVariable Long id, @RequestBody Employee employee) {
        return ResponseEntity.ok(employeeService.update(id, employee, TenantContext.getBarbershopId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        employeeService.deactivate(id, TenantContext.getBarbershopId());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/schedule")
    public ResponseEntity<Employee> setSchedule(@PathVariable Long id,
                                                 @RequestBody Map<String, Object> schedule) {
        return ResponseEntity.ok(employeeService.setSchedule(id, schedule, TenantContext.getBarbershopId()));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<List<Map<String, String>>> getAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam int duration) {
        return ResponseEntity.ok(availabilityService.getAvailableSlots(id, date, duration));
    }
}
