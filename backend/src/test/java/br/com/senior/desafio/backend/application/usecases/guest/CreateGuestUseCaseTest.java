package br.com.senior.desafio.backend.application.usecases.guest;

import br.com.senior.desafio.backend.domain.entities.Guest;
import br.com.senior.desafio.backend.domain.repositories.GuestRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateGuestUseCaseTest {

    @Mock
    private GuestRepository guestRepository;

    @InjectMocks
    private CreateGuestUseCase createGuestUseCase;

    @Test
    @DisplayName("Should create a new guest successfully when document does not exist")
    void execute_shouldCreateGuest_whenDocumentDoesNotExist() {
        var input = new CreateGuestUseCase.Input(
                "John Doe",
                "123.456.789-00",
                "11987654321"
        );

        when(guestRepository.findByDocument(input.document())).thenReturn(Optional.empty());
        when(guestRepository.save(any(Guest.class))).thenAnswer(invocation -> {
            Guest guestToSave = invocation.getArgument(0);
            guestToSave.setId(1L);
            return guestToSave;
        });

        Guest createdGuest = createGuestUseCase.execute(input);

        assertNotNull(createdGuest);
        assertEquals(1L, createdGuest.getId());
        assertEquals(input.name(), createdGuest.getName());
        assertEquals(input.document(), createdGuest.getDocument());
        assertEquals(input.phone(), createdGuest.getPhone());

        verify(guestRepository, times(1)).findByDocument(input.document());
        verify(guestRepository, times(1)).save(any(Guest.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when a guest with the same document already exists")
    void execute_shouldThrowException_whenDocumentAlreadyExists() {
        var input = new CreateGuestUseCase.Input(
                "Jane Doe",
                "111.222.333-44",
                "21912345678"
        );

        Guest existingGuest = new Guest();
        existingGuest.setDocument(input.document());

        when(guestRepository.findByDocument(input.document())).thenReturn(Optional.of(existingGuest));

        var exception = assertThrows(IllegalArgumentException.class, () -> {
            createGuestUseCase.execute(input);
        });

        assertEquals("Guest with this document already exists.", exception.getMessage());

        verify(guestRepository, never()).save(any(Guest.class));
    }
}