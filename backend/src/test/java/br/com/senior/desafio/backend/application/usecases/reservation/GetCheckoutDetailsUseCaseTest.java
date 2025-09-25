package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetCheckoutDetailsUseCaseTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CostCalculationService costCalculationService;

    private GetCheckoutDetailsUseCase getCheckoutDetailsUseCase;

    private final ZoneId hotelZone = ZoneId.of("America/Sao_Paulo");
    private Clock clock;

    @BeforeEach
    void setUp() {
        Instant fixedInstant = LocalDateTime.of(2025, 9, 25, 16, 0, 0).toInstant(hotelZone.getRules().getOffset(Instant.now()));
        clock = Clock.fixed(fixedInstant, hotelZone);

        getCheckoutDetailsUseCase = new GetCheckoutDetailsUseCase(hotelZone, clock, reservationRepository, costCalculationService);
    }

    @Test
    @DisplayName("Should successfully return checkout details when the reservation exists")
    void execute_shouldReturnCheckoutDetails_whenReservationExists() {
        Long reservationId = 1L;
        BigDecimal expectedFinalAmount = new BigDecimal("60.00");

        ZonedDateTime checkinTime = ZonedDateTime.of(2025, 9, 25, 14, 0, 0, 0, hotelZone);
        ZonedDateTime expectedCheckoutTime = ZonedDateTime.now(clock);

        Reservation reservation = new Reservation();
        reservation.setId(reservationId);
        reservation.setActualCheckinDate(checkinTime);
        reservation.setStatus(ReservationStatus.ACTIVE);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        when(costCalculationService.calculateTotalAmount(eq(reservation), eq(checkinTime), eq(expectedCheckoutTime)))
                .thenReturn(expectedFinalAmount);

        Reservation result = getCheckoutDetailsUseCase.execute(reservationId);

        assertNotNull(result);
        assertEquals(reservationId, result.getId());
        assertEquals(expectedFinalAmount, result.getActualTotalAmount());
        assertEquals(expectedCheckoutTime, result.getActualCheckoutDate());

        verify(reservationRepository, times(1)).findById(reservationId);
        verify(costCalculationService, times(1)).calculateTotalAmount(eq(reservation), eq(checkinTime), eq(expectedCheckoutTime));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when the reservation is not found")
    void execute_shouldThrowException_whenReservationNotFound() {
        Long nonExistentReservationId = 99L;

        when(reservationRepository.findById(nonExistentReservationId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            getCheckoutDetailsUseCase.execute(nonExistentReservationId);
        });

        assertEquals("Reservation not found with ID: " + nonExistentReservationId, exception.getMessage());

        verify(costCalculationService, never()).calculateTotalAmount(any(), any(), any());
    }
}