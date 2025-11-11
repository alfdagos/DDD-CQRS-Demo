package it.alf.ddd.interfaces.rest;

/**
 * Request DTO for creating orders.
 */
public record CreateOrderRequest(String customerName, double total) {}
