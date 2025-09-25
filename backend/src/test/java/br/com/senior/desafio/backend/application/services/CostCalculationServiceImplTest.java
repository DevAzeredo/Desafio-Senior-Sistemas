package br.com.senior.desafio.backend.application.services;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;          // Importar
import java.time.ZonedDateTime;  // Importar

import static org.junit.jupiter.api.Assertions.assertEquals;

class CostCalculationServiceImplTest {

    private CostCalculationServiceImpl costCalculationService;
    private Reservation reservation;

    private final ZoneId hotelZone = ZoneId.of("America/Sao_Paulo");

    @BeforeEach
    void setUp() {
        costCalculationService = new CostCalculationServiceImpl(hotelZone);
        reservation = Mockito.mock(Reservation.class);
    }

    @Test
    @DisplayName("Should calculate amount for a single weekday night, no vehicle, on-time checkout")
    void calculateTotalAmount_singleWeekdayNight_noVehicle_onTimeCheckout() {
        LocalDateTime localCheckin = LocalDateTime.of(2025, 9, 22, 14, 0); // segunda
        LocalDateTime localCheckout = LocalDateTime.of(2025, 9, 23, 11, 0); // terça

        ZonedDateTime checkin = localCheckin.atZone(hotelZone);
        ZonedDateTime checkout = localCheckout.atZone(hotelZone);

        Mockito.when(reservation.isWithVehicle()).thenReturn(false);

        BigDecimal expected = new BigDecimal("120.00");
        BigDecimal actual = costCalculationService.calculateTotalAmount(reservation, checkin, checkout);

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("Should calculate amount for a single weekend night, with vehicle, on-time checkout")
    void calculateTotalAmount_singleWeekendNight_withVehicle_onTimeCheckout() {
        LocalDateTime localCheckin = LocalDateTime.of(2025, 9, 20, 14, 0); // sabado
        LocalDateTime localCheckout = LocalDateTime.of(2025, 9, 21, 11, 0); // domingo
        ZonedDateTime checkin = localCheckin.atZone(hotelZone);
        ZonedDateTime checkout = localCheckout.atZone(hotelZone);
        Mockito.when(reservation.isWithVehicle()).thenReturn(true);

        // diária de sabado 180 + veiculo no sabado 20
        BigDecimal expected = new BigDecimal("200.00");
        BigDecimal actual = costCalculationService.calculateTotalAmount(reservation, checkin, checkout);

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("Should calculate amount for multiple nights crossing a weekend, with vehicle")
    void calculateTotalAmount_multipleNights_crossingWeekend_withVehicle() {
        LocalDateTime localCheckin = LocalDateTime.of(2025, 9, 19, 14, 0); // sexta
        LocalDateTime localCheckout = LocalDateTime.of(2025, 9, 22, 11, 0); // segunda
        ZonedDateTime checkin = localCheckin.atZone(hotelZone);
        ZonedDateTime checkout = localCheckout.atZone(hotelZone);
        Mockito.when(reservation.isWithVehicle()).thenReturn(true);

        // noite de Sexta: 120 + 15 = 135
        // noite de Sábado: 180 + 20 = 200
        // noite de Domingo: 180 + 20 = 200
        // total = 135 + 200 + 200 = 535
        BigDecimal expected = new BigDecimal("535.00");
        BigDecimal actual = costCalculationService.calculateTotalAmount(reservation, checkin, checkout);

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("Should apply 50% penalty for late checkout on a weekday")
    void calculateTotalAmount_lateCheckout_onWeekday() {
        LocalDateTime localCheckin = LocalDateTime.of(2025, 9, 22, 14, 0);
        LocalDateTime localCheckout = LocalDateTime.of(2025, 9, 23, 16, 30);
        ZonedDateTime checkin = localCheckin.atZone(hotelZone);
        ZonedDateTime checkout = localCheckout.atZone(hotelZone);
        Mockito.when(reservation.isWithVehicle()).thenReturn(false);

        // diária Segunda 120 + 50% da diária de Terça (120 * 0.5 = 60) = 180
        BigDecimal expected = new BigDecimal("180.00");
        BigDecimal actual = costCalculationService.calculateTotalAmount(reservation, checkin, checkout);

        assertEquals(0, expected.compareTo(actual));
    }
}