package br.com.senior.desafio.backend.infrastructure.persistence.mappers;

import br.com.senior.desafio.backend.domain.entities.Reservation;
import br.com.senior.desafio.backend.infrastructure.persistence.entities.GuestEntity;
import br.com.senior.desafio.backend.infrastructure.persistence.entities.ReservationEntity;

import java.util.stream.Collectors;
import java.util.Collections;

public class ReservationMapper {

    public static Reservation toDomain(ReservationEntity entity) {
        if (entity == null) {
            return null;
        }

        Reservation domain = new Reservation();
        domain.setId(entity.getId());
        domain.setPlannedCheckinDate(entity.getPlannedCheckinDate());
        domain.setPlannedCheckoutDate(entity.getPlannedCheckoutDate());
        domain.setActualCheckinDate(entity.getActualCheckinDate());
        domain.setActualCheckoutDate(entity.getActualCheckoutDate());
        domain.setStatus(entity.getStatus());
        domain.setWithVehicle(entity.isWithVehicle());
        domain.setPlannedTotalAmount(entity.getPlannedTotalAmount());
        domain.setActualTotalAmount(entity.getActualTotalAmount());

        if (entity.getGuests() != null) {
            domain.setGuests(
                    entity.getGuests().stream()
                            .map(GuestMapper::toDomain)
                            .collect(Collectors.toList())
            );
        } else {
            domain.setGuests(Collections.emptyList());
        }

        return domain;
    }

    public static ReservationEntity toEntity(Reservation domain) {
        if (domain == null) {
            return null;
        }

        ReservationEntity entity = new ReservationEntity();
        entity.setId(domain.getId());
        entity.setPlannedCheckinDate(domain.getPlannedCheckinDate());
        entity.setPlannedCheckoutDate(domain.getPlannedCheckoutDate());
        entity.setActualCheckinDate(domain.getActualCheckinDate());
        entity.setActualCheckoutDate(domain.getActualCheckoutDate());
        entity.setStatus(domain.getStatus());
        entity.setWithVehicle(domain.isWithVehicle());
        entity.setPlannedTotalAmount(domain.getPlannedTotalAmount());
        entity.setActualTotalAmount(domain.getActualTotalAmount());

        if (domain.getGuests() != null) {
            entity.setGuests(
                    domain.getGuests().stream()
                            .map(GuestMapper::toEntity)
                            .collect(Collectors.toList())
            );
        } else {
            entity.setGuests(Collections.emptyList());
        }

        return entity;
    }
}