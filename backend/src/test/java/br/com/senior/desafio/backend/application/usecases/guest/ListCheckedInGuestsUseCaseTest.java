package br.com.senior.desafio.backend.application.usecases.guest;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListCheckedInGuestsUseCaseTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ListCheckedInGuestsUseCase listCheckedInGuestsUseCase;

    @Test
    @DisplayName("Should return a distinct list of guests from multiple active reservations")
    void execute_shouldReturnDistinctGuests() {
        Guest guest1 = new Guest();
        guest1.setId(1L);
        guest1.setName("Alice");

        Guest guest2 = new Guest();
        guest2.setId(2L);
        guest2.setName("Bob");

        Reservation reservation1 = new Reservation();
        reservation1.setGuests(List.of(guest1));

        Reservation reservation2 = new Reservation();
        reservation2.setGuests(List.of(guest1, guest2));

        List<Reservation> activeReservations = List.of(reservation1, reservation2);

        when(reservationRepository.findByStatus(ReservationStatus.ACTIVE)).thenReturn(activeReservations);

        List<Guest> result = listCheckedInGuestsUseCase.execute();

        assertNotNull(result);
        assertEquals(2, result.size(), "The list should contain only 2 unique guests");
        assertTrue(result.containsAll(List.of(guest1, guest2)), "The list should contain Alice and Bob");
    }

    @Test
    @DisplayName("Should return an empty list when there are no active reservations")
    void execute_shouldReturnEmptyList_whenNoActiveReservations() {
        when(reservationRepository.findByStatus(ReservationStatus.ACTIVE)).thenReturn(Collections.emptyList());

        List<Guest> result = listCheckedInGuestsUseCase.execute();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return guests from a single active reservation")
    void execute_shouldReturnGuests_fromSingleReservation() {
        Guest guest1 = new Guest();
        guest1.setId(1L);
        Guest guest2 = new Guest();
        guest2.setId(2L);

        Reservation reservation = new Reservation();
        reservation.setGuests(List.of(guest1, guest2));

        when(reservationRepository.findByStatus(ReservationStatus.ACTIVE)).thenReturn(List.of(reservation));

        List<Guest> result = listCheckedInGuestsUseCase.execute();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(guest1, guest2)));
    }
}