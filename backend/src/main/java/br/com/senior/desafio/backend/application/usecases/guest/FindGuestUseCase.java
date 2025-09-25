package br.com.senior.desafio.backend.application.usecases.guest;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.repositories.GuestRepository;

import java.util.List;
import java.util.Optional;

public class FindGuestUseCase {

    private final GuestRepository guestRepository;

    public FindGuestUseCase(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    public Optional<Guest> findByDocument(String document) {
        return guestRepository.findByDocument(document);
    }

    public List<Guest> findByName(String name) {
        return guestRepository.findByNameContaining(name);
    }

    public List<Guest> findByPhone(String phone) {
        return guestRepository.findByPhoneContaining(phone);
    }
}