package com.rikkei.bai2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BookTicketRequest {
    @NotBlank(message = "Flight number is required")
    private String flightNumber;

    @NotBlank(message = "Passenger name cannot be empty")
    private String passengerName;
}
