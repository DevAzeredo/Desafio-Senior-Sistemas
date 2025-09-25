package br.com.senior.desafio.backend.application.usecases.guest;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;

import java.util.List;
import java.util.stream.Collectors;

public class ListCheckedInGuestsUseCase {

    private final ReservationRepository reservationRepository;

    public ListCheckedInGuestsUseCase(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public List<Guest> execute() {
        return reservationRepository.findByStatus(ReservationStatus.ACTIVE)
                .stream()
                .flatMap(reservation -> reservation.getGuests().stream())
                .distinct()
                .collect(Collectors.toList());
    }
}