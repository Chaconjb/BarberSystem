package com.barberia.repository;

import com.barberia.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByBarbershopIdOrderByCreatedAtDesc(Long barbershopId);

    List<AuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);
}
