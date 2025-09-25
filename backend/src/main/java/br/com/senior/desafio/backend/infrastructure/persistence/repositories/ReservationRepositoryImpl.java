package br.com.senior.desafio.backend.infrastructure.persistence.repositories;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.domain.entities.ReservationStatus;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import br.com.senior.desafio.backend.infrastructure.persistence.mappers.ReservationMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ReservationRepositoryImpl implements ReservationRepository {
    private final JpaReservationRepo jpaReservationRepo;
    public ReservationRepositoryImpl(JpaReservationRepo jpaReservationRepo) {
        this.jpaReservationRepo = jpaReservationRepo;
    }

    @Override
    public Reservation save(Reservation reservation) {
        return ReservationMapper.toDomain(jpaReservationRepo.save(ReservationMapper.toEntity(reservation)));
    }

    @Override
    public Optional<Reservation> findById(Long id) {
        return jpaReservationRepo.findById(id).map(ReservationMapper::toDomain);
    }

    @Override
    public List<Reservation> findByStatus(ReservationStatus status) {
        return jpaReservationRepo.findByStatus(status).stream().map(ReservationMapper::toDomain).toList();
    }
}
