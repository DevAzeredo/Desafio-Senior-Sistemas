package br.com.senior.desafio.backend.infrastructure.configuration;

import br.com.senior.desafio.backend.application.services.CostCalculationServiceImpl;
import br.com.senior.desafio.backend.application.usecases.guest.*;
import br.com.senior.desafio.backend.application.usecases.reservation.*;
import br.com.senior.desafio.backend.domain.repositories.GuestRepository;
import br.com.senior.desafio.backend.domain.repositories.ReservationRepository;
import br.com.senior.desafio.backend.domain.services.CostCalculationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreateReservationUseCase createReservationUseCase(ReservationRepository reservationRepository, GuestRepository guestRepository, CostCalculationService costCalculationService, ZoneId hotelZoneId) {
        return new CreateReservationUseCase(reservationRepository, guestRepository, costCalculationService,hotelZoneId);
    }

    @Bean
    public PerformCancelUseCase performCancelUseCase(ReservationRepository reservationRepository) {
        return new PerformCancelUseCase(reservationRepository);
    }
    @Bean
    public PerformCheckInUseCase performCheckInUseCase(ReservationRepository reservationRepository, ZoneId hotelZoneId) {
        return new PerformCheckInUseCase(reservationRepository, Clock.systemUTC(), hotelZoneId);
    }
    @Bean
    public PerformCheckOutUseCase performCheckOutUseCase(ReservationRepository reservationRepository, CostCalculationService costCalculationService) {
        return new PerformCheckOutUseCase(reservationRepository, costCalculationService, Clock.systemUTC());
    }
    @Bean
    public GetCheckoutDetailsUseCase getCheckoutDetailsUseCase(ReservationRepository reservationRepository, CostCalculationService costCalculationService,  ZoneId hotelZoneId) {
        return new GetCheckoutDetailsUseCase(hotelZoneId,Clock.systemUTC(),  reservationRepository, costCalculationService);
    }

    @Bean
    public CreateGuestUseCase createGuestUseCase(GuestRepository guestRepository) {
        return new CreateGuestUseCase(guestRepository);
    }
    @Bean
    public FindGuestUseCase findGuestUseCase(GuestRepository guestRepository) {
        return new FindGuestUseCase(guestRepository);
    }
    @Bean
    public ListCheckedInGuestsUseCase listCheckedInGuestsUseCase(ReservationRepository reservationRepository) {
        return new ListCheckedInGuestsUseCase(reservationRepository);
    }
    @Bean
    public ListPendingCheckInGuestsUseCase listPendingCheckInGuestsUseCase(ReservationRepository reservationRepository) {
        return new ListPendingCheckInGuestsUseCase(reservationRepository);
    }
    @Bean
    public FindReservationsUseCase findReservationsUseCase(ReservationRepository reservationRepository) {
        return new FindReservationsUseCase(reservationRepository);
    }

}
