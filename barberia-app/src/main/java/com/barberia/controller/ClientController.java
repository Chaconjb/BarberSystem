package com.barberia.controller;

import com.barberia.config.TenantContext;
import com.barberia.entity.Appointment;
import com.barberia.entity.Client;
import com.barberia.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public ResponseEntity<List<Client>> getAll() {
        return ResponseEntity.ok(clientService.getAll(TenantContext.getBarbershopId()));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Client>> search(@RequestParam String q) {
        return ResponseEntity.ok(clientService.search(q, TenantContext.getBarbershopId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getById(id, TenantContext.getBarbershopId()));
    }

    @PostMapping
    public ResponseEntity<Client> create(@RequestBody Client client) {
        return ResponseEntity.status(201).body(clientService.create(client, TenantContext.getBarbershopId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> update(@PathVariable Long id, @RequestBody Client client) {
        return ResponseEntity.ok(clientService.update(id, client, TenantContext.getBarbershopId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.delete(id, TenantContext.getBarbershopId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<Appointment>> getHistory(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getHistory(id, TenantContext.getBarbershopId()));
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> getStats(@PathVariable Long id) {
        Client c = clientService.getById(id, TenantContext.getBarbershopId());
        return ResponseEntity.ok(Map.of(
                "totalVisits", c.getTotalVisits(),
                "totalSpent", c.getTotalSpent(),
                "lastVisit", c.getLastVisit() != null ? c.getLastVisit().toString() : ""
        ));
    }
}
