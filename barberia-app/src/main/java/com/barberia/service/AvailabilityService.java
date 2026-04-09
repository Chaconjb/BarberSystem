package com.barberia.service;

import com.barberia.entity.Appointment;
import com.barberia.entity.Employee;
import com.barberia.exception.NotFoundException;
import com.barberia.repository.AppointmentRepository;
import com.barberia.repository.EmployeeRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AvailabilityService {

    private final AppointmentRepository appointmentRepository;
    private final EmployeeRepository employeeRepository;
    private final ObjectMapper objectMapper;

    public AvailabilityService(AppointmentRepository appointmentRepository,
                                EmployeeRepository employeeRepository,
                                ObjectMapper objectMapper) {
        this.appointmentRepository = appointmentRepository;
        this.employeeRepository = employeeRepository;
        this.objectMapper = objectMapper;
    }

    private static final List<Appointment.AppointmentStatus> ACTIVE_STATUSES = List.of(
            Appointment.AppointmentStatus.SCHEDULED,
            Appointment.AppointmentStatus.CONFIRMED,
            Appointment.AppointmentStatus.IN_PROGRESS
    );

    /**
     * Verifica si el barbero está disponible en el rango dado.
     * Requisitos: 10.1, 10.2, 10.3
     */
    public boolean checkBarberAvailability(Long barberId, LocalDate date,
                                            String startTime, String endTime) {
        List<Appointment> existing = appointmentRepository
                .findByBarberIdAndDateAndStatusIn(barberId, date, ACTIVE_STATUSES);

        int newStart = TimeUtils.timeToMinutes(startTime);
        int newEnd = TimeUtils.timeToMinutes(endTime);

        for (Appointment a : existing) {
            int existingStart = a.getStartTime().getHour() * 60 + a.getStartTime().getMinute();
            int existingEnd = a.getEndTime().getHour() * 60 + a.getEndTime().getMinute();
            if (newStart < existingEnd && newEnd > existingStart) {
                return false;
            }
        }
        return true;
    }

    /**
     * Verifica si el horario está dentro del horario laboral del barbero.
     */
    @SuppressWarnings("unchecked")
    public boolean isWithinSchedule(Long barberId, LocalDate date,
                                     String startTime, String endTime) {
        Employee employee = employeeRepository.findById(barberId)
                .orElseThrow(() -> new NotFoundException("Empleado no encontrado: " + barberId));
        if (employee.getSchedule() == null) return false;

        try {
            Map<String, Object> schedule = objectMapper.readValue(employee.getSchedule(), Map.class);
            String dayKey = date.getDayOfWeek().name().toLowerCase();
            // Mapear inglés a español no es necesario, usamos el nombre en inglés
            Map<String, String> daySchedule = (Map<String, String>) schedule.get(dayKey);
            if (daySchedule == null) return false;

            int workStart = TimeUtils.timeToMinutes(daySchedule.get("startTime"));
            int workEnd = TimeUtils.timeToMinutes(daySchedule.get("endTime"));
            int apptStart = TimeUtils.timeToMinutes(startTime);
            int apptEnd = TimeUtils.timeToMinutes(endTime);

            if (apptStart < workStart || apptEnd > workEnd) return false;

            // Verificar que no esté en horario de descanso
            String breakStart = daySchedule.get("breakStart");
            String breakEnd = daySchedule.get("breakEnd");
            if (breakStart != null && breakEnd != null) {
                int bStart = TimeUtils.timeToMinutes(breakStart);
                int bEnd = TimeUtils.timeToMinutes(breakEnd);
                if (apptStart < bEnd && apptEnd > bStart) return false;
            }
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    /**
     * Obtiene slots disponibles para un barbero, fecha y servicio.
     * Requisitos: 3.1 - 3.7
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, String>> getAvailableSlots(Long barberId, LocalDate date,
                                                        int serviceDuration) {
        Employee employee = employeeRepository.findById(barberId)
                .orElseThrow(() -> new NotFoundException("Empleado no encontrado: " + barberId));
        if (employee.getSchedule() == null) return List.of();

        try {
            Map<String, Object> schedule = objectMapper.readValue(employee.getSchedule(), Map.class);
            String dayKey = date.getDayOfWeek().name().toLowerCase();
            Map<String, String> daySchedule = (Map<String, String>) schedule.get(dayKey);
            if (daySchedule == null) return List.of();

            int workStart = TimeUtils.timeToMinutes(daySchedule.get("startTime"));
            int workEnd = TimeUtils.timeToMinutes(daySchedule.get("endTime"));
            Integer breakStart = daySchedule.containsKey("breakStart")
                    ? TimeUtils.timeToMinutes(daySchedule.get("breakStart")) : null;
            Integer breakEnd = daySchedule.containsKey("breakEnd")
                    ? TimeUtils.timeToMinutes(daySchedule.get("breakEnd")) : null;

            List<Map<String, String>> allSlots = new ArrayList<>();
            int current = workStart;
            while (current + serviceDuration <= workEnd) {
                boolean isBreak = breakStart != null && breakEnd != null
                        && current >= breakStart && current < breakEnd;
                if (!isBreak) {
                    String start = TimeUtils.minutesToTime(current);
                    String end = TimeUtils.minutesToTime(current + serviceDuration);
                    allSlots.add(Map.of("startTime", start, "endTime", end));
                }
                current += 15;
            }

            // Filtrar slots ocupados
            List<Map<String, String>> available = new ArrayList<>();
            for (Map<String, String> slot : allSlots) {
                if (checkBarberAvailability(barberId, date, slot.get("startTime"), slot.get("endTime"))) {
                    available.add(slot);
                }
            }

            // Si es hoy, filtrar slots pasados
            if (date.equals(LocalDate.now())) {
                LocalTime now = LocalTime.now();
                int nowMinutes = now.getHour() * 60 + now.getMinute();
                available = available.stream()
                        .filter(s -> TimeUtils.timeToMinutes(s.get("startTime")) > nowMinutes)
                        .toList();
            }

            return available;
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }
}
