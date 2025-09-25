package br.com.senior.desafio.backend.infrastructure.persistence.repositories;

import br.com.senior.desafio.backend.infrastructure.persistence.entities.GuestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaGuestRepo extends JpaRepository<GuestEntity, Long> {
    List<GuestEntity> findByNameContainingIgnoreCase(String name);
    Optional<GuestEntity> findByDocument(String document);
    List<GuestEntity> findByPhoneContaining(String phone);
}
