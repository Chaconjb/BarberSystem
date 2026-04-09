package com.barberia.controller;

import com.barberia.config.TenantContext;
import com.barberia.entity.Service;
import com.barberia.service.ServiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceService serviceService;

    public ServiceController(ServiceService serviceService) {
        this.serviceService = serviceService;
    }

    @GetMapping
    public ResponseEntity<List<Service>> getAll() {
        return ResponseEntity.ok(serviceService.getAll(TenantContext.getBarbershopId()));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Service>> getActive() {
        return ResponseEntity.ok(serviceService.getActive(TenantContext.getBarbershopId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Service> getById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceService.getById(id, TenantContext.getBarbershopId()));
    }

    @PostMapping
    public ResponseEntity<Service> create(@RequestBody Service service) {
        return ResponseEntity.status(201).body(serviceService.create(service, TenantContext.getBarbershopId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Service> update(@PathVariable Long id, @RequestBody Service service) {
        return ResponseEntity.ok(serviceService.update(id, service, TenantContext.getBarbershopId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        serviceService.deactivate(id, TenantContext.getBarbershopId());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Service> activate(@PathVariable Long id) {
        return ResponseEntity.ok(serviceService.activate(id, TenantContext.getBarbershopId()));
    }
}
