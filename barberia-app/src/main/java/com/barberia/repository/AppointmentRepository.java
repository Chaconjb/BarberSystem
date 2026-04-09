package com.barberia.repository;

import com.barberia.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByBarberIdAndDateAndStatusIn(Long barberId, LocalDate date,
                                                        List<Appointment.AppointmentStatus> statuses);

    List<Appointment> findByClientIdAndStatus(Long clientId, Appointment.AppointmentStatus status);

    List<Appointment> findByBarbershopIdAndDate(Long barbershopId, LocalDate date);

    List<Appointment> findByBarbershopId(Long barbershopId);

    List<Appointment> findByClientId(Long clientId);

    boolean existsByClientIdAndStatusIn(Long clientId, List<Appointment.AppointmentStatus> statuses);

    @Query("SELECT a FROM Appointment a WHERE a.barbershopId = :shopId AND a.date >= :start AND a.date <= :end")
    List<Appointment> findByBarbershopIdAndDateBetween(@Param("shopId") Long barbershopId,
                                                        @Param("start") LocalDate start,
                                                        @Param("end") LocalDate end);

    @Query("SELECT a FROM Appointment a WHERE a.barberId = :barberId AND a.date >= :today AND a.status IN ('SCHEDULED','CONFIRMED')")
    List<Appointment> findFutureByBarberId(@Param("barberId") Long barberId,
                                            @Param("today") LocalDate today);
}
