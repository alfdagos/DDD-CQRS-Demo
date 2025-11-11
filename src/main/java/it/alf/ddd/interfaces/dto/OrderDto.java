package it.alf.ddd.interfaces.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO returned by queries and used by REST controllers.
 */
public record OrderDto(UUID id, String customerName, double total, Instant createdAt) {}
