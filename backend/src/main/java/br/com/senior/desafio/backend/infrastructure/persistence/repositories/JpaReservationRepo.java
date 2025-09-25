package br.com.senior.desafio.backend.infrastructure.persistence.repositories;

import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.infrastructure.persistence.entities.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface JpaReservationRepo extends JpaRepository<ReservationEntity, Long>{
    List<ReservationEntity> findByStatus(ReservationStatus status);
}

