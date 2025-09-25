package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.ZonedDateTime;

public class PerformCheckOutUseCase {

    private final ReservationRepository reservationRepository;
    private final CostCalculationService costCalculationService;
    private final Clock clock;

    public PerformCheckOutUseCase(ReservationRepository reservationRepository,
                                  CostCalculationService costCalculationService,
                                  Clock clock) {
        this.reservationRepository = reservationRepository;
        this.costCalculationService = costCalculationService;
        this.clock = clock;
    }

    public Reservation execute(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with ID: " + reservationId));

        ZonedDateTime universalCheckoutTime = ZonedDateTime.now(clock);

        BigDecimal finalAmount = costCalculationService.calculateTotalAmount(
                reservation,
                reservation.getActualCheckinDate(),
                universalCheckoutTime
        );

        reservation.performCheckout(finalAmount, universalCheckoutTime);

        return reservationRepository.save(reservation);
    }
}