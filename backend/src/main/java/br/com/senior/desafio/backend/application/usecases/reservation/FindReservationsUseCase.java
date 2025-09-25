package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;

import java.util.List;

public class FindReservationsUseCase {

    private final ReservationRepository reservationRepository;

    public FindReservationsUseCase(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public List<Reservation> execute(Input input) {
        return reservationRepository.findByStatus(input.status())
                .stream()
                .toList();
    }
    public record Input(ReservationStatus status) {}
}
