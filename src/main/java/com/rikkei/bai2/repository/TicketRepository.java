package com.rikkei.bai2.repository;

import com.rikkei.bai2.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query(value = "SELECT CASE WHEN TIMESTAMPDIFF(HOUR, NOW(), f.departure_time) < 24 THEN 1 ELSE 0 END " +
                   "FROM flights f JOIN tickets t ON f.id = t.flight_id WHERE t.id = :ticketId", nativeQuery = true)
    Integer isFlightLessThan24Hours(@Param("ticketId") Long ticketId);
}
