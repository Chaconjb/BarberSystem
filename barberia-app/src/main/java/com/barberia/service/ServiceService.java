package com.barberia.service;

import com.barberia.entity.Appointment;
import com.barberia.entity.Service;
import com.barberia.exception.ConflictException;
import com.barberia.exception.NotFoundException;
import com.barberia.exception.ValidationException;
import com.barberia.repository.AppointmentRepository;
import com.barberia.repository.ServiceRepository;

import java.math.BigDecimal;
import java.util.List;

@org.springframework.stereotype.Service
public class ServiceService {

    private final ServiceRepository serviceRepository;
    private final AppointmentRepository appointmentRepository;

    public ServiceService(ServiceRepository serviceRepository,
                          AppointmentRepository appointmentRepository) {
        this.serviceRepository = serviceRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<Service> getAll(Long barbershopId) {
        return serviceRepository.findByBarbershopId(barbershopId);
    }

    public List<Service> getActive(Long barbershopId) {
        return serviceRepository.findByBarbershopIdAndIsActive(barbershopId, true);
    }

    public Service getById(Long id, Long barbershopId) {
        Service s = serviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Servicio no encontrado: " + id));
        if (!s.getBarbershopId().equals(barbershopId)) {
            throw new NotFoundException("Servicio no encontrado: " + id);
        }
        return s;
    }

    public Service create(Service service, Long barbershopId) {
        validate(service);
        service.setBarbershopId(barbershopId);
        service.setIsActive(true);
        return serviceRepository.save(service);
    }

    public Service update(Long id, Service updated, Long barbershopId) {
        Service existing = getById(id, barbershopId);
        validate(updated);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setDuration(updated.getDuration());
        existing.setPrice(updated.getPrice());
        existing.setCategory(updated.getCategory());
        return serviceRepository.save(existing);
    }

    public void deactivate(Long id, Long barbershopId) {
        Service service = getById(id, barbershopId);
        // Verificar citas futuras activas
        List<Appointment> future = appointmentRepository
                .findByBarbershopId(barbershopId)
                .stream()
                .filter(a -> a.getServiceId().equals(id) &&
                        !a.getDate().isBefore(java.time.LocalDate.now()) &&
                        (a.getStatus() == Appointment.AppointmentStatus.SCHEDULED ||
                         a.getStatus() == Appointment.AppointmentStatus.CONFIRMED))
                .toList();
        if (!future.isEmpty()) {
            throw new ConflictException("El servicio tiene citas activas y no puede desactivarse");
        }
        service.setIsActive(false);
        serviceRepository.save(service);
    }

    public Service activate(Long id, Long barbershopId) {
        Service service = getById(id, barbershopId);
        service.setIsActive(true);
        return serviceRepository.save(service);
    }

    private void validate(Service s) {
        if (s.getName() == null || s.getName().trim().length() < 3) {
            throw new ValidationException("El nombre del servicio debe tener al menos 3 caracteres");
        }
        if (s.getDuration() == null || s.getDuration() % 15 != 0) {
            throw new ValidationException("La duración debe ser múltiplo de 15 minutos");
        }
        if (s.getDuration() < 15 || s.getDuration() > 240) {
            throw new ValidationException("La duración debe estar entre 15 y 240 minutos");
        }
        if (s.getPrice() == null || s.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El precio debe ser mayor a 0");
        }
    }
}
