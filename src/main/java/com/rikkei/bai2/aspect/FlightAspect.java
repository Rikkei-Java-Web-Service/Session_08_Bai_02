package com.rikkei.bai2.aspect;

import com.rikkei.bai2.model.ErrorLog;
import com.rikkei.bai2.repository.ErrorLogRepository;
import com.rikkei.bai2.repository.TicketRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class FlightAspect {

    private final TicketRepository ticketRepository;
    private final ErrorLogRepository errorLogRepository;

    public FlightAspect(TicketRepository ticketRepository, ErrorLogRepository errorLogRepository) {
        this.ticketRepository = ticketRepository;
        this.errorLogRepository = errorLogRepository;
    }

    @Around("execution(* com.rikkei.bai2.service.TicketService.bookTicket(..))")
    public Object sanitizeData(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof String && i == 1) { // 2nd parameter is passengerName
                String name = (String) args[i];
                args[i] = name.trim().replaceAll("\\s+", " ").toUpperCase();
            }
        }
        return joinPoint.proceed(args);
    }

    @Before(value = "execution(* com.rikkei.bai2.service.TicketService.cancelTicket(..)) && args(ticketId)", argNames = "ticketId")
    public void enforceBusinessRule(Long ticketId) {
        Integer isLessThan24h = ticketRepository.isFlightLessThan24Hours(ticketId);
        // If query returns 1, it means less than 24h. If it returns 0 or null, it's either >=24h or not found.
        if (isLessThan24h != null && isLessThan24h == 1) {
            throw new RuntimeException("Cannot cancel ticket within 24 hours of departure");
        }
    }

    @AfterThrowing(value = "execution(* com.rikkei.bai2.service.TicketService.*(..))", throwing = "ex")
    public void logFailure(JoinPoint joinPoint, Exception ex) {
        ErrorLog log = ErrorLog.builder()
                .timestamp(LocalDateTime.now())
                .methodName(joinPoint.getSignature().toShortString())
                .exceptionMessage(ex.getMessage())
                .build();
        errorLogRepository.save(log);
    }
}
