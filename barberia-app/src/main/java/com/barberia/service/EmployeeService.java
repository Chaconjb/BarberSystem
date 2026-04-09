package com.barberia.service;

import com.barberia.entity.Employee;
import com.barberia.exception.ConflictException;
import com.barberia.exception.NotFoundException;
import com.barberia.exception.ValidationException;
import com.barberia.repository.EmployeeRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ObjectMapper objectMapper;

    public EmployeeService(EmployeeRepository employeeRepository, ObjectMapper objectMapper) {
        this.employeeRepository = employeeRepository;
        this.objectMapper = objectMapper;
    }

    public List<Employee> getAll(Long barbershopId) {
        return employeeRepository.findByBarbershopId(barbershopId);
    }

    public List<Employee> getActive(Long barbershopId) {
        return employeeRepository.findByBarbershopIdAndIsActive(barbershopId, true);
    }

    public Employee getById(Long id, Long barbershopId) {
        Employee e = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Empleado no encontrado: " + id));
        if (!e.getBarbershopId().equals(barbershopId)) {
            throw new NotFoundException("Empleado no encontrado: " + id);
        }
        return e;
    }

    public Employee create(Employee employee, Long barbershopId) {
        validateEmployee(employee, barbershopId, null);
        employee.setBarbershopId(barbershopId);
        employee.setIsActive(true);
        return employeeRepository.save(employee);
    }

    public Employee update(Long id, Employee updated, Long barbershopId) {
        Employee existing = getById(id, barbershopId);
        validateEmployee(updated, barbershopId, id);
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setRole(updated.getRole());
        existing.setSpecialties(updated.getSpecialties());
        existing.setHireDate(updated.getHireDate());
        existing.setHourlyRate(updated.getHourlyRate());
        existing.setCommissionRate(updated.getCommissionRate());
        return employeeRepository.save(existing);
    }

    public void deactivate(Long id, Long barbershopId) {
        Employee e = getById(id, barbershopId);
        e.setIsActive(false);
        employeeRepository.save(e);
    }

    public Employee setSchedule(Long id, Map<String, Object> schedule, Long barbershopId) {
        Employee e = getById(id, barbershopId);
        validateSchedule(schedule);
        try {
            e.setSchedule(objectMapper.writeValueAsString(schedule));
        } catch (JsonProcessingException ex) {
            throw new ValidationException("Formato de horario inválido");
        }
        return employeeRepository.save(e);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getSchedule(Long id, Long barbershopId) {
        Employee e = getById(id, barbershopId);
        if (e.getSchedule() == null) return Map.of();
        try {
            return objectMapper.readValue(e.getSchedule(), Map.class);
        } catch (JsonProcessingException ex) {
            return Map.of();
        }
    }

    private void validateEmployee(Employee e, Long barbershopId, Long excludeId) {
        if (e.getFirstName() == null || e.getFirstName().isBlank()) {
            throw new ValidationException("El nombre es obligatorio");
        }
        if (e.getLastName() == null || e.getLastName().isBlank()) {
            throw new ValidationException("El apellido es obligatorio");
        }
        if (e.getHireDate() == null) {
            throw new ValidationException("La fecha de contratación es obligatoria");
        }
        if (e.getCommissionRate() != null) {
            double rate = e.getCommissionRate().doubleValue();
            if (rate < 0 || rate > 100) {
                throw new ValidationException("La comisión debe estar entre 0 y 100");
            }
        }
        // Unicidad de email por barbería
        if (e.getEmail() != null && !e.getEmail().isBlank()) {
            employeeRepository.findByEmailAndBarbershopId(e.getEmail(), barbershopId)
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(excludeId)) {
                            throw new ConflictException("Ya existe un empleado con ese email en esta barbería");
                        }
                    });
        }
    }

    @SuppressWarnings("unchecked")
    private void validateSchedule(Map<String, Object> schedule) {
        if (schedule == null || schedule.isEmpty()) {
            throw new ValidationException("El horario debe tener al menos un día configurado");
        }
        String[] days = {"monday","tuesday","wednesday","thursday","friday","saturday","sunday"};
        for (String day : days) {
            if (schedule.containsKey(day)) {
                Map<String, String> daySchedule = (Map<String, String>) schedule.get(day);
                String start = daySchedule.get("startTime");
                String end = daySchedule.get("endTime");
                if (start == null || end == null) {
                    throw new ValidationException("El día " + day + " debe tener startTime y endTime");
                }
                int startMin = TimeUtils.timeToMinutes(start);
                int endMin = TimeUtils.timeToMinutes(end);
                if (startMin >= endMin) {
                    throw new ValidationException("startTime debe ser anterior a endTime en " + day);
                }
                String breakStart = daySchedule.get("breakStart");
                String breakEnd = daySchedule.get("breakEnd");
                if (breakStart != null && breakEnd != null) {
                    int bStart = TimeUtils.timeToMinutes(breakStart);
                    int bEnd = TimeUtils.timeToMinutes(breakEnd);
                    if (bStart >= bEnd) {
                        throw new ValidationException("breakStart debe ser anterior a breakEnd en " + day);
                    }
                    if (bStart < startMin || bEnd > endMin) {
                        throw new ValidationException("El descanso debe estar dentro del horario laboral en " + day);
                    }
                }
            }
        }
    }
}
