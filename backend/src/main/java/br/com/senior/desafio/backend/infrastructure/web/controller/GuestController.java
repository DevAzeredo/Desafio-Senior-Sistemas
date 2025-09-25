package br.com.senior.desafio.backend.infrastructure.web.controller;

import br.com.senior.desafio.backend.application.usecases.guest.*;
import br.com.senior.desafio.backend.domain.entities.Guest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/guest")
public class GuestController {

    private final CreateGuestUseCase createGuestUseCase;
    private final FindGuestUseCase findGuestUseCase;
    private final ListCheckedInGuestsUseCase listCheckedInGuestsUseCase;
    private final ListPendingCheckInGuestsUseCase listPendingCheckInGuestsUseCase;

    public GuestController(
            CreateGuestUseCase createGuestUseCase,
            FindGuestUseCase findGuestUseCase,
            ListCheckedInGuestsUseCase listCheckedInGuestsUseCase,
            ListPendingCheckInGuestsUseCase listPendingCheckInGuestsUseCase
    ) {
        this.createGuestUseCase = createGuestUseCase;
        this.findGuestUseCase = findGuestUseCase;
        this.listCheckedInGuestsUseCase = listCheckedInGuestsUseCase;
        this.listPendingCheckInGuestsUseCase = listPendingCheckInGuestsUseCase;
    }

    @PostMapping
    public ResponseEntity<Guest> createGuest(@RequestBody CreateGuestUseCase.Input input) {
        Guest guest = createGuestUseCase.execute(input);
        return ResponseEntity.ok(guest);
    }

    @GetMapping
    public ResponseEntity<?> findGuests(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String document,
            @RequestParam(required = false) String phone
    ) {
        if (document != null && !document.isEmpty()) {
            return findGuestUseCase.findByDocument(document)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }

        if (name != null && !name.isEmpty()) {
            List<Guest> guests = findGuestUseCase.findByName(name);
            return ResponseEntity.ok(guests);
        }

        if (phone != null && !phone.isEmpty()) {
            List<Guest> guests = findGuestUseCase.findByPhone(phone);
            return ResponseEntity.ok(guests);
        }

        return ResponseEntity.badRequest().body("Please provide one of the following search parameters: name, document or phone.");
    }

    @GetMapping("/checked-in")
    public ResponseEntity<List<Guest>> getCheckedInGuests() {
        List<Guest> guests = listCheckedInGuestsUseCase.execute();
        return ResponseEntity.ok(guests);
    }

    @GetMapping("/pending-check-in")
    public ResponseEntity<List<Guest>> getPendingCheckInGuests() {
        List<Guest> guests = listPendingCheckInGuestsUseCase.execute();
        return ResponseEntity.ok(guests);
    }
}