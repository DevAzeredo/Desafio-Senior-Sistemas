package br.com.senior.desafio.backend.domain.entities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    private final ZoneId hotelZone = ZoneId.of("America/Sao_Paulo");

    @Test
    @DisplayName("Should perform check-in successfully when all conditions are met")
    void performCheckin_shouldSucceed_whenConditionsAreMet() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setPlannedCheckinDate(LocalDateTime.of(2025, 9, 21, 14, 0));

        ZonedDateTime universalCheckinTime = LocalDateTime.of(2025, 9, 21, 14, 30).atZone(hotelZone);

        reservation.performCheckin(universalCheckinTime, hotelZone);

        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
        assertEquals(universalCheckinTime, reservation.getActualCheckinDate());
    }

    @Test
    @DisplayName("Should throw exception when trying to check in on a non-PENDING reservation")
    void performCheckin_shouldThrowException_whenStatusIsNotPending() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.setPlannedCheckinDate(LocalDateTime.now());

        ZonedDateTime now = ZonedDateTime.now(hotelZone);

        var exception = assertThrows(IllegalStateException.class, () -> {
            reservation.performCheckin(now, hotelZone);
        });
        assertTrue(exception.getMessage().contains("Check-in is only allowed for PENDING reservations."));
    }

    @Test
    @DisplayName("Should throw exception when trying to check in on a different date than planned")
    void performCheckin_shouldThrowException_whenDateIsDifferentFromPlanned() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setPlannedCheckinDate(LocalDateTime.of(2025, 9, 21, 14, 0));

        ZonedDateTime wrongUniversalTime = LocalDateTime.of(2025, 9, 22, 15, 0).atZone(hotelZone);

        var exception = assertThrows(IllegalStateException.class, () -> {
            reservation.performCheckin(wrongUniversalTime, hotelZone);
        });
        assertTrue(exception.getMessage().contains("Check-in is only allowed on the planned date"));
    }

    @Test
    @DisplayName("Should throw exception when trying to check in before 2 PM")
    void performCheckin_shouldThrowException_whenTimeIsBefore2PM() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setPlannedCheckinDate(LocalDateTime.of(2025, 9, 21, 14, 0));

        ZonedDateTime earlyUniversalTime = LocalDateTime.of(2025, 9, 21, 13, 59).atZone(hotelZone);

        var exception = assertThrows(IllegalStateException.class, () -> {
            reservation.performCheckin(earlyUniversalTime, hotelZone);
        });
        assertTrue(exception.getMessage().contains("Check-in is only allowed after 2 PM"));
    }

    @Test
    @DisplayName("Should perform checkout successfully for an ACTIVE reservation")
    void performCheckout_shouldSucceed_whenStatusIsActive() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.ACTIVE);

        ZonedDateTime actualCheckin = LocalDateTime.of(2025, 9, 20, 14, 0).atZone(hotelZone);
        reservation.setActualCheckinDate(actualCheckin);

        BigDecimal finalAmount = new BigDecimal("270.0");
        ZonedDateTime universalCheckoutTime = LocalDateTime.of(2025, 9, 21, 18, 0).atZone(hotelZone); // Checkout no dia seguinte

        reservation.performCheckout(finalAmount, universalCheckoutTime);

        assertEquals(ReservationStatus.COMPLETED, reservation.getStatus());
        assertEquals(universalCheckoutTime, reservation.getActualCheckoutDate());
        assertEquals(0, finalAmount.compareTo(reservation.getActualTotalAmount()));
    }

    @Test
    @DisplayName("Should throw exception when trying to check out a non-ACTIVE reservation")
    void performCheckout_shouldThrowException_whenStatusIsNotActive() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        BigDecimal finalAmount = new BigDecimal("100.00");
        ZonedDateTime now = ZonedDateTime.now(hotelZone);

        var exception = assertThrows(IllegalStateException.class, () -> {
            reservation.performCheckout(finalAmount, now);
        });
        assertTrue(exception.getMessage().contains("Checkout is only allowed for ACTIVE reservations."));
    }

    @Test
    @DisplayName("Should successfully cancel a PENDING reservation")
    void cancel_shouldSucceed_whenStatusIsPending() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.cancel();
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    @DisplayName("Should throw exception when trying to cancel a non-PENDING reservation")
    void cancel_shouldThrowException_whenStatusIsNotPending() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.ACTIVE);
        var exception = assertThrows(IllegalStateException.class, reservation::cancel);
        assertTrue(exception.getMessage().contains("Cancellation is only allowed for PENDING reservations."));
    }
}