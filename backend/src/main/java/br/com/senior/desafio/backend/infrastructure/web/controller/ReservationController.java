package br.com.senior.desafio.backend.infrastructure.web.controller;

import br.com.senior.desafio.backend.application.usecases.reservation.*;
import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {
    private final CreateReservationUseCase createReservationUseCase;
    private final PerformCheckInUseCase performCheckInUseCase;
    private final PerformCheckOutUseCase performCheckOutUseCase;
    private final FindReservationsUseCase findReservationsUseCase;
    private final PerformCancelUseCase performCancelUseCase;
    private final GetCheckoutDetailsUseCase getCheckoutDetailsUseCase;

    public ReservationController(CreateReservationUseCase createReservationUseCase, PerformCheckInUseCase performCheckInUseCase, PerformCheckOutUseCase performCheckOutUseCase, FindReservationsUseCase findReservationsUseCase, PerformCancelUseCase performCancelUseCase, GetCheckoutDetailsUseCase getCheckoutDetailsUseCase) {
        this.createReservationUseCase = createReservationUseCase;
        this.performCheckInUseCase = performCheckInUseCase;
        this.performCheckOutUseCase = performCheckOutUseCase;
        this.findReservationsUseCase = findReservationsUseCase;
        this.performCancelUseCase = performCancelUseCase;
        this.getCheckoutDetailsUseCase = getCheckoutDetailsUseCase;
    }

    @PostMapping
     public ResponseEntity<Reservation> createReservation(@RequestBody CreateReservationUseCase.Input input) {
        Reservation reservation = createReservationUseCase.execute(input);
        return ResponseEntity.ok(reservation);
     }

    @PostMapping("checkIn")
     public ResponseEntity<Reservation> checkIn(Long reservationId) {
        Reservation reservation = performCheckInUseCase.execute(reservationId);
        return ResponseEntity.ok(reservation);
     }

    @PostMapping("checkOut")
    public ResponseEntity<Reservation> checkOut(Long reservationId) {
        Reservation reservation = performCheckOutUseCase.execute(reservationId);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("checkout-details")
    public ResponseEntity<Reservation> getCheckoutDetails(Long reservationId) {
        Reservation reservation = getCheckoutDetailsUseCase.execute(reservationId);
        return ResponseEntity.ok(reservation);
    }

    @PostMapping("cancel")
    public ResponseEntity<Reservation> cancel(Long reservationId) {
        Reservation reservation = performCancelUseCase.execute(reservationId);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("pending-checkin")
    public ResponseEntity<List<Reservation>> listPedingCheckinReservations() {
        FindReservationsUseCase.Input input = new FindReservationsUseCase.Input(ReservationStatus.PENDING);
        List<Reservation> reservation = findReservationsUseCase.execute(input);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("cancelled")
    public ResponseEntity<List<Reservation>> listCancelledReservations() {
        FindReservationsUseCase.Input input = new FindReservationsUseCase.Input(ReservationStatus.CANCELLED);
        List<Reservation> reservation = findReservationsUseCase.execute(input);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("completed")
    public ResponseEntity<List<Reservation>> listCompletedReservations() {
        FindReservationsUseCase.Input input = new FindReservationsUseCase.Input(ReservationStatus.COMPLETED);
        List<Reservation> reservation = findReservationsUseCase.execute(input);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("in-house")
    public ResponseEntity<List<Reservation>> listInhouseReservations() {
        FindReservationsUseCase.Input input = new FindReservationsUseCase.Input(ReservationStatus.ACTIVE);
        List<Reservation> reservation = findReservationsUseCase.execute(input);
        return ResponseEntity.ok(reservation);
    }
}
