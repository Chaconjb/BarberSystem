package com.barberia.repository;

import com.barberia.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByBarbershopIdAndIsActive(Long barbershopId, Boolean isActive);

    List<Employee> findByBarbershopId(Long barbershopId);

    Optional<Employee> findByEmailAndBarbershopId(String email, Long barbershopId);
}
