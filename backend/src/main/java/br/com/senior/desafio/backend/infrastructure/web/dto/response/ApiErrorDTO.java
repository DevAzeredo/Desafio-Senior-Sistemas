package br.com.senior.desafio.backend.infrastructure.web.dto.response;
public record ApiErrorDTO(String message, Integer status, java.time.LocalDateTime timestamp) {}