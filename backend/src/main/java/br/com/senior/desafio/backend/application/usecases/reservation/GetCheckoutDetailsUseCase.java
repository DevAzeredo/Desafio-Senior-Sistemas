package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class GetCheckoutDetailsUseCase {
    private final ZoneId hotelZone;
    private final Clock clock;
    private final ReservationRepository reservationRepository;
    private final CostCalculationService costCalculationService;

    public GetCheckoutDetailsUseCase(ZoneId hotelZone, Clock clock, ReservationRepository reservationRepository, CostCalculationService costCalculationService) {
        this.hotelZone = hotelZone;
        this.clock = clock;
        this.reservationRepository = reservationRepository;
        this.costCalculationService = costCalculationService;
    }

    public Reservation execute(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with ID: " + reservationId));

        ZonedDateTime checkoutTime = ZonedDateTime.now(clock);

        BigDecimal finalAmount = costCalculationService.calculateTotalAmount(reservation,reservation.getActualCheckinDate(), checkoutTime);
        reservation.performCheckout(finalAmount, checkoutTime);

        return reservation;
    }
}
