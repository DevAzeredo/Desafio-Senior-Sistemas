package br.com.senior.desafio.backend.application.usecases.guest;

import static org.junit.jupiter.api.Assertions.*;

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

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListPendingCheckInGuestsUseCaseTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ListPendingCheckInGuestsUseCase listPendingCheckInGuestsUseCase;

    @Test
    @DisplayName("Should return a distinct list of guests from multiple PENDING reservations")
    void execute_shouldReturnDistinctGuestsFromPendingReservations() {
        Guest guest1 = new Guest();
        guest1.setId(1L);
        guest1.setName("Carlos");

        Guest guest2 = new Guest();
        guest2.setId(2L);
        guest2.setName("Diana");

        Reservation reservation1 = new Reservation();
        reservation1.setGuests(List.of(guest1));

        Reservation reservation2 = new Reservation();
        reservation2.setGuests(List.of(guest1, guest2));

        List<Reservation> pendingReservations = List.of(reservation1, reservation2);

        when(reservationRepository.findByStatus(ReservationStatus.PENDING)).thenReturn(pendingReservations);

        List<Guest> result = listPendingCheckInGuestsUseCase.execute();

        assertNotNull(result);
        assertEquals(2, result.size(), "The list should contain only 2 unique guests");
        assertTrue(result.containsAll(List.of(guest1, guest2)), "The list should contain Carlos and Diana");
    }

    @Test
    @DisplayName("Should return an empty list when there are no PENDING reservations")
    void execute_shouldReturnEmptyList_whenNoPendingReservations() {
        when(reservationRepository.findByStatus(ReservationStatus.PENDING)).thenReturn(Collections.emptyList());

        List<Guest> result = listPendingCheckInGuestsUseCase.execute();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}