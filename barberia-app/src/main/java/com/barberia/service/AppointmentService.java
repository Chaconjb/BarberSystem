package com.barberia.service;

import com.barberia.entity.Appointment;
import com.barberia.entity.Service;
import com.barberia.exception.ConflictException;
import com.barberia.exception.NotFoundException;
import com.barberia.exception.ValidationException;
import com.barberia.repository.AppointmentRepository;
import com.barberia.repository.ClientRepository;
import com.barberia.repository.ServiceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@org.springframework.stereotype.Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceRepository serviceRepository;
    private final ClientRepository clientRepository;
    private final AvailabilityService availabilityService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                               ServiceRepository serviceRepository,
                               ClientRepository clientRepository,
                               AvailabilityService availabilityService) {
        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.clientRepository = clientRepository;
        this.availabilityService = availabilityService;
    }

    public List<Appointment> getByDate(LocalDate date, Long barbershopId) {
        return appointmentRepository.findByBarbershopIdAndDate(barbershopId, date);
    }

    public List<Appointment> getAll(Long barbershopId) {
        return appointmentRepository.findByBarbershopId(barbershopId);
    }

    public Appointment getById(Long id, Long barbershopId) {
        Appointment a = appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cita no encontrada: " + id));
        if (!a.getBarbershopId().equals(barbershopId)) {
            throw new NotFoundException("Cita no encontrada: " + id);
        }
        return a;
    }

    @Transactional
    public Appointment create(Appointment appointment, Long barbershopId) {
        // Validar entidades referenciadas
        Service service = serviceRepository.findById(appointment.getServiceId())
                .filter(s -> s.getBarbershopId().equals(barbershopId) && Boolean.TRUE.equals(s.getIsActive()))
                .orElseThrow(() -> new ValidationException("Servicio no válido"));

        clientRepository.findById(appointment.getClientId())
                .filter(c -> c.getBarbershopId().equals(barbershopId))
                .orElseThrow(() -> new ValidationException("Cliente no válido"));

        if (appointment.getDate() == null || appointment.getDate().isBefore(LocalDate.now())) {
            throw new ValidationException("La fecha no puede ser en el pasado");
        }

        String startTime = appointment.getStartTime().toString();
        String endTime = TimeUtils.calculateEndTime(startTime, service.getDuration());

        // Verificar disponibilidad
        if (!availabilityService.checkBarberAvailability(
                appointment.getBarberId(), appointment.getDate(), startTime, endTime)) {
            throw new ConflictException("El barbero no está disponible en ese horario");
        }

        // Verificar horario laboral
        if (!availabilityService.isWithinSchedule(
                appointment.getBarberId(), appointment.getDate(), startTime, endTime)) {
            throw new ValidationException("El horario está fuera del horario laboral del barbero");
        }

        appointment.setBarbershopId(barbershopId);
        appointment.setEndTime(LocalTime.parse(endTime));
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointment.setPrice(service.getPrice());
        appointment.setPaymentStatus(Appointment.PaymentStatus.PENDING);

        Appointment saved = appointmentRepository.save(appointment);
        return saved;
    }

    @Transactional
    public Appointment update(Long id, Appointment updated, Long barbershopId) {
        Appointment existing = getById(id, barbershopId);
        assertModifiable(existing);

        Service service = serviceRepository.findById(updated.getServiceId())
                .filter(s -> s.getBarbershopId().equals(barbershopId) && Boolean.TRUE.equals(s.getIsActive()))
                .orElseThrow(() -> new ValidationException("Servicio no válido"));

        String startTime = updated.getStartTime().toString();
        String endTime = TimeUtils.calculateEndTime(startTime, service.getDuration());

        if (!availabilityService.checkBarberAvailability(
                updated.getBarberId(), updated.getDate(), startTime, endTime)) {
            throw new ConflictException("El barbero no está disponible en ese horario");
        }

        existing.setBarberId(updated.getBarberId());
        existing.setServiceId(updated.getServiceId());
        existing.setDate(updated.getDate());
        existing.setStartTime(updated.getStartTime());
        existing.setEndTime(LocalTime.parse(endTime));
        existing.setNotes(updated.getNotes());
        existing.setPrice(service.getPrice());
        return appointmentRepository.save(existing);
    }

    @Transactional
    public Appointment markCompleted(Long id, Long barbershopId) {
        Appointment a = getById(id, barbershopId);
        assertModifiable(a);
        a.setStatus(Appointment.AppointmentStatus.COMPLETED);
        a.setPaymentStatus(Appointment.PaymentStatus.PAID);
        Appointment saved = appointmentRepository.save(a);
        updateClientStats(a.getClientId(), a.getPrice());
        return saved;
    }

    @Transactional
    public Appointment markNoShow(Long id, Long barbershopId) {
        Appointment a = getById(id, barbershopId);
        assertModifiable(a);
        a.setStatus(Appointment.AppointmentStatus.NO_SHOW);
        return appointmentRepository.save(a);
    }

    @Transactional
    public Appointment cancel(Long id, String reason, Long barbershopId) {
        Appointment a = getById(id, barbershopId);
        assertModifiable(a);
        a.setStatus(Appointment.AppointmentStatus.CANCELLED);
        a.setCancellationReason(reason);
        return appointmentRepository.save(a);
    }

    public List<Map<String, String>> getAvailableSlots(Long barberId, LocalDate date,
                                                        Long serviceId, Long barbershopId) {
        Service service = serviceRepository.findById(serviceId)
                .filter(s -> s.getBarbershopId().equals(barbershopId) && Boolean.TRUE.equals(s.getIsActive()))
                .orElseThrow(() -> new ValidationException("Servicio no válido"));
        return availabilityService.getAvailableSlots(barberId, date, service.getDuration());
    }

    private void assertModifiable(Appointment a) {
        if (a.getStatus() == Appointment.AppointmentStatus.COMPLETED ||
            a.getStatus() == Appointment.AppointmentStatus.CANCELLED ||
            a.getStatus() == Appointment.AppointmentStatus.NO_SHOW) {
            throw new ValidationException("No se puede modificar una cita en estado " + a.getStatus());
        }
    }

    private void updateClientStats(Long clientId, BigDecimal price) {
        clientRepository.findById(clientId).ifPresent(client -> {
            client.setTotalVisits(client.getTotalVisits() + 1);
            client.setTotalSpent(client.getTotalSpent().add(price));
            client.setLastVisit(java.time.LocalDateTime.now());
            clientRepository.save(client);
        });
    }
}
