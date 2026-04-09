package com.barberia.repository;

import com.barberia.entity.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {

    List<Service> findByBarbershopId(Long barbershopId);

    List<Service> findByBarbershopIdAndIsActive(Long barbershopId, Boolean isActive);
}
