package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class PerformCheckInUseCase {

    private final ReservationRepository reservationRepository;
    private final Clock clock;
    private final ZoneId hotelZone;


    public PerformCheckInUseCase(ReservationRepository reservationRepository, Clock clock, ZoneId hotelZone) {
        this.reservationRepository = reservationRepository;
        this.clock = clock;
        this.hotelZone = hotelZone;
    }

    public Reservation execute(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with ID: " + reservationId));

        ZonedDateTime universalCurrentTime = ZonedDateTime.now(clock);
        reservation.performCheckin(universalCurrentTime, hotelZone);

        return reservationRepository.save(reservation);
    }
}