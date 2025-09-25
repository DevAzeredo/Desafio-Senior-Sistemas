package br.com.senior.desafio.backend.application.usecases.guest;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.repositories.GuestRepository;

public class CreateGuestUseCase {
    private final GuestRepository guestRepository;

    public CreateGuestUseCase(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    public Guest execute(Input input) {
        guestRepository.findByDocument(input.document()).ifPresent(guest -> {
            throw new IllegalArgumentException("Guest with this document already exists.");
        });

        Guest newGuest = new Guest();
        newGuest.setName(input.name());
        newGuest.setDocument(input.document());
        newGuest.setPhone(input.phone());

        return guestRepository.save(newGuest);
    }

    public record Input(String name, String document, String phone) {}
}