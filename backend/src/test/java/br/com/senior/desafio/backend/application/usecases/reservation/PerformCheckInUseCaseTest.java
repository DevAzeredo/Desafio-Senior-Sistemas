package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PerformCheckInUseCaseTest {

    @Mock
    private ReservationRepository reservationRepository;

    private Clock clock;
    private final ZoneId hotelZone = ZoneId.of("America/Sao_Paulo");

    private PerformCheckInUseCase performCheckInUseCase;

    @BeforeEach
    void setUp() {
        LocalDateTime localFixedTime = LocalDateTime.of(2025, 9, 22, 15, 10);
        ZonedDateTime zonedFixedTime = localFixedTime.atZone(hotelZone);
        clock = Clock.fixed(zonedFixedTime.toInstant(), hotelZone);
        performCheckInUseCase = new PerformCheckInUseCase(reservationRepository, clock, hotelZone);
    }
    @Test
    @DisplayName("Should perform check-in and save the reservation when it is valid")
    void execute_shouldPerformCheckIn_whenReservationIsValid() {
        Long reservationId = 1L;
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setPlannedCheckinDate(LocalDateTime.now(clock));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation updatedReservation = performCheckInUseCase.execute(reservationId);

        assertNotNull(updatedReservation);
        assertEquals(ReservationStatus.ACTIVE, updatedReservation.getStatus());
        assertEquals(ZonedDateTime.now(clock), updatedReservation.getActualCheckinDate());

        verify(reservationRepository, times(1)).findById(reservationId);
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when reservation is not found")
    void execute_shouldThrowException_whenReservationNotFound() {
        Long nonExistentId = 99L;
        when(reservationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        var exception = assertThrows(IllegalArgumentException.class, () -> {
            performCheckInUseCase.execute(nonExistentId);
        });

        assertEquals("Reservation not found with ID: " + nonExistentId, exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should propagate IllegalStateException when entity's business rule prevents check-in")
    void execute_shouldPropagateException_whenEntityPreventsCheckIn() {
        Long reservationId = 2L;
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.ACTIVE);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        assertThrows(IllegalStateException.class, () -> {
            performCheckInUseCase.execute(reservationId);
        });

        verify(reservationRepository, never()).save(any(Reservation.class));
    }
}