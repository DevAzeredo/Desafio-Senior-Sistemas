package br.com.senior.desafio.backend.infrastructure.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import java.time.ZoneId;

@Configuration
public class TimeZoneConfig {

    @Value("${hotel.timezone}")
    private String hotelTimeZone;

    @Bean
    public ZoneId hotelZoneId() {
        return ZoneId.of(hotelTimeZone);
    }
}