package com.barberia.controller;

import com.barberia.config.TenantContext;
import com.barberia.entity.Appointment;
import com.barberia.service.AppointmentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long shopId = TenantContext.getBarbershopId();
        if (date != null) {
            return ResponseEntity.ok(appointmentService.getByDate(date, shopId));
        }
        return ResponseEntity.ok(appointmentService.getAll(shopId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getById(id, TenantContext.getBarbershopId()));
    }

    @PostMapping
    public ResponseEntity<Appointment> create(@RequestBody Appointment appointment) {
        return ResponseEntity.status(201)
                .body(appointmentService.create(appointment, TenantContext.getBarbershopId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Appointment> update(@PathVariable Long id, @RequestBody Appointment appointment) {
        return ResponseEntity.ok(appointmentService.update(id, appointment, TenantContext.getBarbershopId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id,
                                        @RequestParam(required = false) String reason) {
        appointmentService.cancel(id, reason, TenantContext.getBarbershopId());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<Appointment> complete(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.markCompleted(id, TenantContext.getBarbershopId()));
    }

    @PatchMapping("/{id}/no-show")
    public ResponseEntity<Appointment> noShow(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.markNoShow(id, TenantContext.getBarbershopId()));
    }

    @GetMapping("/available-slots")
    public ResponseEntity<Map<String, Object>> getAvailableSlots(
            @RequestParam Long barberId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Long serviceId) {
        Long shopId = TenantContext.getBarbershopId();
        List<Map<String, String>> slots = appointmentService.getAvailableSlots(barberId, date, serviceId, shopId);
        return ResponseEntity.ok(Map.of(
                "barberId", barberId,
                "date", date.toString(),
                "serviceId", serviceId,
                "slots", slots
        ));
    }
}
