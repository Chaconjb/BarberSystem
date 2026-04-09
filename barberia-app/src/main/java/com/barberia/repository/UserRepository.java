package com.barberia.repository;

import com.barberia.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsernameAndBarbershopId(String username, Long barbershopId);

    Optional<User> findByUsernameAndBarbershopIdAndIsActive(String username, Long barbershopId, Boolean isActive);

    Optional<User> findByUsername(String username);
}
