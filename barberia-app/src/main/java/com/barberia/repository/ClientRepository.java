package com.barberia.repository;

import com.barberia.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByBarbershopId(Long barbershopId);

    Optional<Client> findByPhoneAndBarbershopId(String phone, Long barbershopId);

    @Query("SELECT c FROM Client c WHERE c.barbershopId = :barbershopId AND " +
           "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "c.phone LIKE CONCAT('%', :query, '%')) " +
           "ORDER BY c.lastName ASC")
    List<Client> searchByBarbershopId(@Param("barbershopId") Long barbershopId,
                                       @Param("query") String query);
}
