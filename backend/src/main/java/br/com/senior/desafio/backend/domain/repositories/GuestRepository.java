package br.com.senior.desafio.backend.domain.repositories;

import br.com.senior.desafio.backend.domain.entities.Guest;

import java.util.List;
import java.util.Optional;

public interface GuestRepository {
    Guest save(Guest guest);
    Optional<Guest> findById(Long id);
    List<Guest> findByNameContaining(String name);
    Optional<Guest> findByDocument(String document);
    List<Guest> findByPhoneContaining(String phone);
}
