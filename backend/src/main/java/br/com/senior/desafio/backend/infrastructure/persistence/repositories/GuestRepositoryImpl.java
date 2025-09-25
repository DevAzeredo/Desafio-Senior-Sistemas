package br.com.senior.desafio.backend.infrastructure.persistence.repositories;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.repositories.GuestRepository;
import br.com.senior.desafio.backend.infrastructure.persistence.mappers.GuestMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public class GuestRepositoryImpl implements GuestRepository {
    private final JpaGuestRepo jpaGuestRepo;

    public GuestRepositoryImpl(JpaGuestRepo jpaGuestRepo) {
        this.jpaGuestRepo = jpaGuestRepo;
    }

    @Override
    public Guest save(Guest guest) {
        return GuestMapper.toDomain(jpaGuestRepo.save(GuestMapper.toEntity(guest)));
    }

    @Override
    public Optional<Guest> findById(Long id) {
        return jpaGuestRepo.findById(id).map(GuestMapper::toDomain);
    }

    @Override
    public List<Guest> findByNameContaining(String name) {
        return jpaGuestRepo.findByNameContainingIgnoreCase(name).stream().map(GuestMapper::toDomain).toList();
    }

    @Override
    public Optional<Guest> findByDocument(String document) {
        return jpaGuestRepo.findByDocument(document).map(GuestMapper::toDomain);
    }

    @Override
    public List<Guest> findByPhoneContaining(String phone) {
        return jpaGuestRepo.findByPhoneContaining(phone).stream().map(GuestMapper::toDomain).toList();
    }

}
