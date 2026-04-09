package com.barberia.service;

import com.barberia.entity.Appointment;
import com.barberia.entity.Client;
import com.barberia.exception.ConflictException;
import com.barberia.exception.NotFoundException;
import com.barberia.exception.ValidationException;
import com.barberia.repository.AppointmentRepository;
import com.barberia.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final AppointmentRepository appointmentRepository;

    public ClientService(ClientRepository clientRepository,
                         AppointmentRepository appointmentRepository) {
        this.clientRepository = clientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<Client> getAll(Long barbershopId) {
        return clientRepository.findByBarbershopId(barbershopId);
    }

    public Client getById(Long id, Long barbershopId) {
        Client c = clientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cliente no encontrado: " + id));
        if (!c.getBarbershopId().equals(barbershopId)) {
            throw new NotFoundException("Cliente no encontrado: " + id);
        }
        return c;
    }

    public List<Client> search(String query, Long barbershopId) {
        return clientRepository.searchByBarbershopId(barbershopId, query);
    }

    public Client create(Client client, Long barbershopId) {
        validate(client);
        clientRepository.findByPhoneAndBarbershopId(client.getPhone(), barbershopId)
                .ifPresent(c -> { throw new ConflictException("Ya existe un cliente con ese teléfono"); });
        client.setBarbershopId(barbershopId);
        client.setTotalVisits(0);
        client.setTotalSpent(java.math.BigDecimal.ZERO);
        return clientRepository.save(client);
    }

    public Client update(Long id, Client updated, Long barbershopId) {
        Client existing = getById(id, barbershopId);
        validate(updated);
        // Verificar unicidad de teléfono si cambió
        if (!existing.getPhone().equals(updated.getPhone())) {
            clientRepository.findByPhoneAndBarbershopId(updated.getPhone(), barbershopId)
                    .ifPresent(c -> { throw new ConflictException("Ya existe un cliente con ese teléfono"); });
        }
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setBirthDate(updated.getBirthDate());
        existing.setGender(updated.getGender());
        existing.setNotes(updated.getNotes());
        existing.setPreferences(updated.getPreferences());
        return clientRepository.save(existing);
    }

    public void delete(Long id, Long barbershopId) {
        Client client = getById(id, barbershopId);
        boolean hasFuture = appointmentRepository.existsByClientIdAndStatusIn(
                id, List.of(Appointment.AppointmentStatus.SCHEDULED, Appointment.AppointmentStatus.CONFIRMED));
        if (hasFuture) {
            throw new ConflictException("El cliente tiene citas futuras activas y no puede eliminarse");
        }
        clientRepository.delete(client);
    }

    public List<Appointment> getHistory(Long id, Long barbershopId) {
        getById(id, barbershopId); // validar acceso
        return appointmentRepository.findByClientId(id);
    }

    private void validate(Client c) {
        if (c.getFirstName() == null || c.getFirstName().isBlank()) {
            throw new ValidationException("El nombre es obligatorio");
        }
        if (c.getLastName() == null || c.getLastName().isBlank()) {
            throw new ValidationException("El apellido es obligatorio");
        }
        if (c.getPhone() == null || c.getPhone().isBlank()) {
            throw new ValidationException("El teléfono es obligatorio");
        }
    }
}
