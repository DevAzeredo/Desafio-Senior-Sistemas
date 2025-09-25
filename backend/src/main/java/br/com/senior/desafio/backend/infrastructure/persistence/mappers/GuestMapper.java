package br.com.senior.desafio.backend.infrastructure.persistence.mappers;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.infrastructure.persistence.entities.GuestEntity;
public class GuestMapper {

    public static Guest toDomain(GuestEntity entity) {
        if (entity == null) {
            return null;
        }

        Guest domain = new Guest();
        domain.setId(entity.getId());
        domain.setName(entity.getName());
        domain.setDocument(entity.getDocument());
        domain.setPhone(entity.getPhone());
        return domain;
    }


    public static GuestEntity toEntity(Guest domain) {
        if (domain == null) {
            return null;
        }

        GuestEntity entity = new GuestEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setDocument(domain.getDocument());
        entity.setPhone(domain.getPhone());
        return entity;
    }
}