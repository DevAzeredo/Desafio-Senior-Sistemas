package br.com.senior.desafio.backend.domain.entities;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Guest {
    private Long id;
    private String name;
    private String document;
    private String phone;
}