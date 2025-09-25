package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PerformCancelUseCaseTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private PerformCancelUseCase performCancelUseCase;

    @Test
    @DisplayName("Should successfully cancel a reservation when it exists")
    void execute_shouldCancelReservation_whenReservationExists() {
        Long reservationId = 1L;

        Reservation reservation = new Reservation();
        reservation.setId(reservationId);
        reservation.setStatus(ReservationStatus.PENDING);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation result = performCancelUseCase.execute(reservationId);

        assertNotNull(result, "The result should not be null.");
        assertEquals(reservationId, result.getId(), "The reservation ID should be the same.");

        assertEquals(ReservationStatus.CANCELLED, result.getStatus(), "The reservation status should be CANCELED.");

        verify(reservationRepository, times(1)).findById(reservationId);
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    @DisplayName("Should throw exception when trying to cancel a non-existent reservation")
    void execute_shouldThrowException_whenReservationNotFound() {
        Long nonExistentReservationId = 99L;

        when(reservationRepository.findById(nonExistentReservationId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            performCancelUseCase.execute(nonExistentReservationId);
        });

        assertEquals("Reservation not found with ID: " + nonExistentReservationId, exception.getMessage());

        verify(reservationRepository, never()).save(any(Reservation.class));
    }
}