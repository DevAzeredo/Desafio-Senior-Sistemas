package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PerformCancelUseCase {

    private final ReservationRepository reservationRepository;

    public PerformCancelUseCase(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public Reservation execute(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with ID: " + reservationId));

        reservation.cancel();

        return reservationRepository.save(reservation);
    }
}
