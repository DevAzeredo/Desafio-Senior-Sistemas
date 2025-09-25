package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.GuestRepository;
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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateReservationUseCaseTest {

    @Mock
    private GuestRepository guestRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CostCalculationService costCalculationService;

    private CreateReservationUseCase createReservationUseCase;
    private final ZoneId hotelZone = ZoneId.of("America/Sao_Paulo");

    @BeforeEach
    void setUp() {
        createReservationUseCase = new CreateReservationUseCase(
                reservationRepository,
                guestRepository,
                costCalculationService,
                hotelZone
        );
    }

    @Test
    @DisplayName("Should create reservation successfully when input is valid")
    void execute_shouldCreateReservation_whenInputIsValid() {
        var input = new CreateReservationUseCase.Input(
                List.of(1L, 2L),
                LocalDateTime.of(2025, 10, 20, 14, 0),
                LocalDateTime.of(2025, 10, 25, 12, 0),
                true
        );

        Guest guest1 = new Guest();
        guest1.setId(1L);
        Guest guest2 = new Guest();
        guest2.setId(2L);

        BigDecimal expectedCost = new BigDecimal("120.00");

        when(guestRepository.findById(1L)).thenReturn(Optional.of(guest1));
        when(guestRepository.findById(2L)).thenReturn(Optional.of(guest2));
        when(costCalculationService.calculateTotalAmount(any(Reservation.class), any(), any())).thenReturn(expectedCost);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation result = createReservationUseCase.execute(input);

        assertNotNull(result);
        assertEquals(2, result.getGuests().size());
        assertEquals(ReservationStatus.PENDING, result.getStatus());
        assertEquals(input.plannedCheckinDate(), result.getPlannedCheckinDate());
        assertEquals(input.plannedCheckoutDate(), result.getPlannedCheckoutDate());
        assertTrue(result.isWithVehicle());
        assertEquals(0, expectedCost.compareTo(result.getPlannedTotalAmount()));

        verify(guestRepository, times(2)).findById(anyLong());
        verify(costCalculationService, times(1)).calculateTotalAmount(any(Reservation.class), any(), any());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when a guest is not found")
    void execute_shouldThrowException_whenGuestIsNotFound() {
        var input = new CreateReservationUseCase.Input(
                List.of(1L, 99L),
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(1),
                false
        );

        Guest guest1 = new Guest();
        guest1.setId(1L);

        when(guestRepository.findById(1L)).thenReturn(Optional.of(guest1));
        when(guestRepository.findById(99L)).thenReturn(Optional.empty());

        var exception = assertThrows(IllegalArgumentException.class, () -> {
            createReservationUseCase.execute(input);
        });

        assertEquals("Guest with ID 99 not found.", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when guest list is empty")
    void execute_shouldThrowException_whenGuestListIsEmpty() {
        var input = new CreateReservationUseCase.Input(
                Collections.emptyList(),
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(1),
                false
        );

        var exception = assertThrows(IllegalArgumentException.class, () -> {
            createReservationUseCase.execute(input);
        });

        assertEquals("At least one guest is required to create a reservation.", exception.getMessage());
        verify(guestRepository, never()).findById(anyLong());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }
}