package com.rikkei.bai2.service;

import com.rikkei.bai2.model.Flight;
import com.rikkei.bai2.model.Ticket;
import com.rikkei.bai2.repository.FlightRepository;
import com.rikkei.bai2.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    public TicketService(FlightRepository flightRepository, TicketRepository ticketRepository) {
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
                
        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No available seats on this flight");
        }
        
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);
        
        Ticket ticket = Ticket.builder()
                .flightId(flight.getId())
                .passengerName(passengerName)
                .status("BOOKED")
                .build();
                
        return ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
                
        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Ticket is already canceled");
        }
        
        ticket.setStatus("CANCELED");
        ticketRepository.save(ticket);
        
        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);
    }
}
