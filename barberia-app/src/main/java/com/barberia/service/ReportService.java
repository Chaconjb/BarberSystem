package com.barberia.service;

import com.barberia.entity.Appointment;
import com.barberia.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final AppointmentRepository appointmentRepository;

    public ReportService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public Map<String, Object> getDailySummary(LocalDate date, Long barbershopId) {
        List<Appointment> all = appointmentRepository.findByBarbershopIdAndDate(barbershopId, date);

        long total = all.size();
        long completed = all.stream().filter(a -> a.getStatus() == Appointment.AppointmentStatus.COMPLETED).count();
        long cancelled = all.stream().filter(a -> a.getStatus() == Appointment.AppointmentStatus.CANCELLED).count();
        long noShows = all.stream().filter(a -> a.getStatus() == Appointment.AppointmentStatus.NO_SHOW).count();

        BigDecimal revenue = all.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.COMPLETED)
                .map(Appointment::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("date", date.toString());
        result.put("totalAppointments", total);
        result.put("completedAppointments", completed);
        result.put("cancelledAppointments", cancelled);
        result.put("noShows", noShows);
        result.put("totalRevenue", revenue);
        return result;
    }

    public Map<String, Object> getMonthlyReport(int year, int month, Long barbershopId) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Appointment> all = appointmentRepository.findByBarbershopId(barbershopId).stream()
                .filter(a -> !a.getDate().isBefore(start) && !a.getDate().isAfter(end)
                        && a.getStatus() == Appointment.AppointmentStatus.COMPLETED)
                .toList();

        BigDecimal totalRevenue = all.stream().map(Appointment::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalAppointments = all.size();
        BigDecimal avgTicket = totalAppointments > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalAppointments), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Ingresos por día
        Map<String, BigDecimal> revenueByDayMap = new TreeMap<>();
        for (Appointment a : all) {
            String key = a.getDate().toString();
            revenueByDayMap.merge(key, a.getPrice(), BigDecimal::add);
        }
        List<Map<String, Object>> revenueByDay = revenueByDayMap.entrySet().stream()
                .map(e -> Map.<String, Object>of("date", e.getKey(), "revenue", e.getValue()))
                .collect(Collectors.toList());

        // Clientes nuevos vs recurrentes
        Set<Long> clientIds = all.stream().map(Appointment::getClientId).collect(Collectors.toSet());
        int newClients = 0, returningClients = 0;
        for (Long clientId : clientIds) {
            Optional<Appointment> first = appointmentRepository.findByClientId(clientId).stream()
                    .filter(a -> a.getStatus() == Appointment.AppointmentStatus.COMPLETED)
                    .min(Comparator.comparing(Appointment::getDate));
            if (first.isPresent() && !first.get().getDate().isBefore(start) && !first.get().getDate().isAfter(end)) {
                newClients++;
            } else {
                returningClients++;
            }
        }

        // Servicios populares
        Map<Long, Long> serviceCount = all.stream()
                .collect(Collectors.groupingBy(Appointment::getServiceId, Collectors.counting()));
        List<Map<String, Object>> topServices = serviceCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> Map.<String, Object>of("serviceId", e.getKey(), "count", e.getValue()))
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("year", year);
        result.put("month", month);
        result.put("totalRevenue", totalRevenue);
        result.put("totalAppointments", totalAppointments);
        result.put("newClients", newClients);
        result.put("returningClients", returningClients);
        result.put("averageTicket", avgTicket);
        result.put("revenueByDay", revenueByDay);
        result.put("topServices", topServices);
        return result;
    }

    public Map<String, Object> getRevenueReport(LocalDate startDate, LocalDate endDate, Long barbershopId) {
        List<Appointment> all = appointmentRepository.findByBarbershopId(barbershopId).stream()
                .filter(a -> !a.getDate().isBefore(startDate) && !a.getDate().isAfter(endDate)
                        && a.getStatus() == Appointment.AppointmentStatus.COMPLETED)
                .toList();

        BigDecimal total = all.stream().map(Appointment::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("startDate", startDate.toString());
        result.put("endDate", endDate.toString());
        result.put("totalRevenue", total);
        result.put("totalAppointments", all.size());
        return result;
    }

    public List<Map<String, Object>> getPopularServices(LocalDate startDate, LocalDate endDate, Long barbershopId) {
        List<Appointment> all = appointmentRepository.findByBarbershopId(barbershopId).stream()
                .filter(a -> !a.getDate().isBefore(startDate) && !a.getDate().isAfter(endDate)
                        && a.getStatus() == Appointment.AppointmentStatus.COMPLETED)
                .toList();

        return all.stream()
                .collect(Collectors.groupingBy(Appointment::getServiceId, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .map(e -> Map.<String, Object>of("serviceId", e.getKey(), "count", e.getValue()))
                .collect(Collectors.toList());
    }
}
