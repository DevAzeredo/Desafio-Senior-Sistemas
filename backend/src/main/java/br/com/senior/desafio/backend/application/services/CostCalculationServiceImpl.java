package br.com.senior.desafio.backend.application.services;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class CostCalculationServiceImpl implements CostCalculationService {
    private final ZoneId hotelZone;

    private static final BigDecimal WEEKDAY_RATE = new BigDecimal("120.00");
    private static final BigDecimal WEEKEND_RATE = new BigDecimal("180.00");
    private static final BigDecimal WEEKDAY_VEHICLE_RATE = new BigDecimal("15.00");
    private static final BigDecimal WEEKEND_VEHICLE_RATE = new BigDecimal("20.00");

    public CostCalculationServiceImpl(ZoneId hotelZone) {
        this.hotelZone = hotelZone;
    }


    @Override
    public BigDecimal calculateTotalAmount(Reservation reservation, ZonedDateTime checkinTime, ZonedDateTime checkoutTime) {
        LocalDateTime localCheckin = checkinTime.withZoneSameInstant(hotelZone).toLocalDateTime();
        LocalDateTime localCheckout = checkoutTime.withZoneSameInstant(hotelZone).toLocalDateTime();

        BigDecimal totalCost = BigDecimal.ZERO;

        LocalDate initialDate = localCheckin.toLocalDate();
        LocalDate finalDate = localCheckout.toLocalDate();

        while (initialDate.isBefore(finalDate)) {
            totalCost = totalCost.add(getDailyRateFor(initialDate));
            if (reservation.isWithVehicle()) {
                totalCost = totalCost.add(getVehicleRateFor(initialDate));
            }
            initialDate = initialDate.plusDays(1);
        }

        // Multa por checkout tardio
        if (localCheckout.toLocalTime().isAfter(LocalTime.of(12, 0))) {
            BigDecimal dailyRateForCheckoutDay = getDailyRateFor(localCheckout.toLocalDate());
            BigDecimal penalty = dailyRateForCheckoutDay.multiply(new BigDecimal("0.5"));
            totalCost = totalCost.add(penalty);
        }

        return totalCost;
    }

    private BigDecimal getDailyRateFor(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return WEEKEND_RATE;
        }
        return WEEKDAY_RATE;
    }

    private BigDecimal getVehicleRateFor(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return WEEKEND_VEHICLE_RATE;
        }
        return WEEKDAY_VEHICLE_RATE;
    }
}