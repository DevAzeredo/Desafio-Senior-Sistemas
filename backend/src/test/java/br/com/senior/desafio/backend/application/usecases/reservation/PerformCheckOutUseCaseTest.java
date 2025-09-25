package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PerformCheckOutUseCaseTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CostCalculationService costCalculationService;

    private PerformCheckOutUseCase performCheckOutUseCase;

    private Clock clock;
    private final ZoneId hotelZone = ZoneId.of("America/Sao_Paulo");

    @BeforeEach
    void setUp() {
        Instant fixedInstant = ZonedDateTime.of(2025, 9, 25, 12, 0, 0, 0, hotelZone).toInstant();
        clock = Clock.fixed(fixedInstant, hotelZone);

        performCheckOutUseCase = new PerformCheckOutUseCase(reservationRepository, costCalculationService, clock);
    }

    @Test
    @DisplayName("Should perform checkout successfully when reservation is valid")
    void execute_shouldPerformCheckout_whenReservationIsValid() {
        Long reservationId = 1L;
        ZonedDateTime checkinTime = ZonedDateTime.of(2025, 9, 23, 15, 0, 0, 0, hotelZone);
        ZonedDateTime expectedCheckoutTime = ZonedDateTime.now(clock);
        BigDecimal finalCost = new BigDecimal("240.00");

        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.setActualCheckinDate(checkinTime);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(costCalculationService.calculateTotalAmount(eq(reservation), eq(checkinTime), eq(expectedCheckoutTime))).thenReturn(finalCost);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation updatedReservation = performCheckOutUseCase.execute(reservationId);

        assertNotNull(updatedReservation);
        assertEquals(ReservationStatus.COMPLETED, updatedReservation.getStatus());
        assertEquals(0, finalCost.compareTo(updatedReservation.getActualTotalAmount()));
        assertEquals(expectedCheckoutTime, updatedReservation.getActualCheckoutDate());

        verify(reservationRepository, times(1)).findById(reservationId);
        verify(costCalculationService, times(1)).calculateTotalAmount(eq(reservation), eq(checkinTime), eq(expectedCheckoutTime));
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when reservation is not found")
    void execute_shouldThrowException_whenReservationNotFound() {
        Long nonExistentId = 99L;
        when(reservationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        var exception = assertThrows(IllegalArgumentException.class, () -> {
            performCheckOutUseCase.execute(nonExistentId);
        });

        assertEquals("Reservation not found with ID: " + nonExistentId, exception.getMessage());
        verify(costCalculationService, never()).calculateTotalAmount(any(), any(), any());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should propagate IllegalStateException when entity's business rule prevents checkout")
    void execute_shouldPropagateException_whenEntityPreventsCheckout() {
        Long reservationId = 2L;
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setActualCheckinDate(ZonedDateTime.now(clock).minusDays(1));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(costCalculationService.calculateTotalAmount(any(), any(), any())).thenReturn(BigDecimal.TEN);

        assertThrows(IllegalStateException.class, () -> {
            performCheckOutUseCase.execute(reservationId);
        });

        verify(reservationRepository, never()).save(any(Reservation.class));
    }
}