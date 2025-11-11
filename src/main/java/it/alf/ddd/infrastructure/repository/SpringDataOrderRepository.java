package it.alf.ddd.infrastructure.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.alf.ddd.infrastructure.persistence.OrderEntity;

@Repository
public interface SpringDataOrderRepository extends JpaRepository<OrderEntity, UUID> {
}
