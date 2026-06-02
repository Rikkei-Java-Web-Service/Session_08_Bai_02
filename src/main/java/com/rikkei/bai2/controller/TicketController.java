package com.rikkei.bai2.controller;

import com.rikkei.bai2.dto.BookTicketRequest;
import com.rikkei.bai2.model.Ticket;
import com.rikkei.bai2.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/book")
    public ResponseEntity<?> book(@Valid @RequestBody BookTicketRequest request) {
        Ticket ticket = ticketService.bookTicket(request.getFlightNumber(), request.getPassengerName());
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<?> cancel(@PathVariable Long ticketId) {
        ticketService.cancelTicket(ticketId);
        return ResponseEntity.ok("Ticket canceled successfully");
    }
}
