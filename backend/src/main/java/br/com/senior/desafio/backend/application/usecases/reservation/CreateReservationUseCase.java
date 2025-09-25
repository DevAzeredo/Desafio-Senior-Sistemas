package br.com.senior.desafio.backend.application.usecases.reservation;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.GuestRepository;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class CreateReservationUseCase {
    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;
    private final CostCalculationService costCalculationService;
    private final ZoneId hotelZone;

    public CreateReservationUseCase(ReservationRepository reservationRepository,
                                    GuestRepository guestRepository,
                                    CostCalculationService costCalculationService,
                                    ZoneId hotelZone) {
        this.reservationRepository = reservationRepository;
        this.guestRepository = guestRepository;
        this.costCalculationService = costCalculationService;
        this.hotelZone = hotelZone;
    }

    public Reservation execute(Input input) {
        List<Guest> guests = input.guestIds().stream()
                .map(id -> guestRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Guest with ID " + id + " not found.")))
                .collect(Collectors.toList());

        if (guests.isEmpty()) {
            throw new IllegalArgumentException("At least one guest is required to create a reservation.");
        }

        Reservation reservation = new Reservation();
        reservation.setGuests(guests);
        reservation.setPlannedCheckinDate(input.plannedCheckinDate());
        reservation.setPlannedCheckoutDate(input.plannedCheckoutDate());
        reservation.setWithVehicle(input.withVehicle());
        reservation.setStatus(ReservationStatus.PENDING);

        ZonedDateTime zonedCheckin = input.plannedCheckinDate().atZone(hotelZone);
        ZonedDateTime zonedCheckout = input.plannedCheckoutDate().atZone(hotelZone);

        BigDecimal plannedTotalAmount = costCalculationService.calculateTotalAmount(reservation, zonedCheckin, zonedCheckout);
        reservation.setPlannedTotalAmount(plannedTotalAmount);

        return reservationRepository.save(reservation);
    }

    public record Input(List<Long> guestIds, LocalDateTime plannedCheckinDate, LocalDateTime plannedCheckoutDate, boolean withVehicle) {}
}