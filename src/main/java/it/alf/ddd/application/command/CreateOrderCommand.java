package it.alf.ddd.application.command;

/**
 * Command to create a new order.
 * Uses a record to represent an immutable command DTO.
 */
public record CreateOrderCommand(String customerName, double total) {}
