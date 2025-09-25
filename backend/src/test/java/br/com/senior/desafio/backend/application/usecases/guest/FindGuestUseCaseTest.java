package br.com.senior.desafio.backend.application.usecases.guest;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.repositories.GuestRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FindGuestUseCaseTest {

    @Mock
    private GuestRepository guestRepository;

    @InjectMocks
    private FindGuestUseCase findGuestUseCase;

    @Test
    @DisplayName("findByDocument should call repository and return guest when found")
    void findByDocument_shouldReturnGuest_whenFound() {
        String document = "123.456.789-00";
        Guest mockGuest = new Guest();
        mockGuest.setDocument(document);

        when(guestRepository.findByDocument(document)).thenReturn(Optional.of(mockGuest));

        Optional<Guest> result = findGuestUseCase.findByDocument(document);

        assertTrue(result.isPresent());
        assertEquals(document, result.get().getDocument());
        verify(guestRepository, times(1)).findByDocument(document);
    }

    @Test
    @DisplayName("findByDocument should call repository and return empty when not found")
    void findByDocument_shouldReturnEmpty_whenNotFound() {
        String document = "000.000.000-00";
        when(guestRepository.findByDocument(document)).thenReturn(Optional.empty());

        Optional<Guest> result = findGuestUseCase.findByDocument(document);

        assertTrue(result.isEmpty());
        verify(guestRepository, times(1)).findByDocument(document);
    }

    @Test
    @DisplayName("findByName should call repository and return a list of guests")
    void findByName_shouldReturnListOfGuests() {
        String name = "John";
        Guest guest1 = new Guest();
        guest1.setName("John Doe");
        List<Guest> mockList = List.of(guest1);

        when(guestRepository.findByNameContaining(name)).thenReturn(mockList);

        List<Guest> result = findGuestUseCase.findByName(name);

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(guestRepository, times(1)).findByNameContaining(name);
    }

    @Test
    @DisplayName("findByPhone should call repository and return a list of guests")
    void findByPhone_shouldReturnListOfGuests() {
        String phone = "999";
        Guest guest1 = new Guest();
        guest1.setPhone("11999887766");
        List<Guest> mockList = List.of(guest1);

        when(guestRepository.findByPhoneContaining(phone)).thenReturn(mockList);

        List<Guest> result = findGuestUseCase.findByPhone(phone);

        assertEquals(1, result.size());
        assertEquals("11999887766", result.get(0).getPhone());
        verify(guestRepository, times(1)).findByPhoneContaining(phone);
    }
}