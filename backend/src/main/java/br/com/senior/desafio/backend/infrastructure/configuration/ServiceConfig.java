package br.com.senior.desafio.backend.infrastructure.configuration;

import br.com.senior.desafio.backend.application.services.CostCalculationServiceImpl;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;
@Configuration
public class ServiceConfig {
    @Bean
    public CostCalculationService costCalculationService(ZoneId hotelZoneId) {
        return new CostCalculationServiceImpl(hotelZoneId);
    }
}
