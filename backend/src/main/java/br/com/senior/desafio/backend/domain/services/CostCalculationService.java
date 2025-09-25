package br.com.senior.desafio.backend.domain.services;
import br.com.senior.desafio.backend.domain.entities.Reservation;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

public interface CostCalculationService {
    BigDecimal calculateTotalAmount(Reservation reservation, ZonedDateTime checkinTime, ZonedDateTime checkoutTime);
}
