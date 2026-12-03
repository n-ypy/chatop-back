package com.openclassrooms.chatop.service;

import static com.openclassrooms.chatop.support.RentalFixtures.owner;
import static com.openclassrooms.chatop.support.RentalFixtures.rental;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.openclassrooms.chatop.dto.MessageRequest;
import com.openclassrooms.chatop.entity.Message;
import com.openclassrooms.chatop.entity.Rental;
import com.openclassrooms.chatop.entity.User;
import com.openclassrooms.chatop.exception.ForbiddenException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.repository.MessageRepository;
import com.openclassrooms.chatop.repository.RentalRepository;
import com.openclassrooms.chatop.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    private static final String SENDER_EMAIL = "owner2@test.com";
    private static final MessageRequest REQUEST = new MessageRequest(1, 2, "Bonjour");

    @Mock
    private MessageRepository messageRepository;
    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private MessageService messageService;

    @Test
    void sendSavesTheMessageLinkedToTheRentalAndTheUser() {
        Rental rental = rental(1, owner(1));
        User sender = owner(2);
        when(rentalRepository.findById(1)).thenReturn(Optional.of(rental));
        when(userRepository.findById(2)).thenReturn(Optional.of(sender));

        messageService.send(SENDER_EMAIL, REQUEST);

        ArgumentCaptor<Message> saved = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(saved.capture());
        assertThat(saved.getValue().getRental()).isSameAs(rental);
        assertThat(saved.getValue().getUser()).isSameAs(sender);
        assertThat(saved.getValue().getMessage()).isEqualTo("Bonjour");
    }

    @Test
    void sendRejectsUnknownRental() {
        when(rentalRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> messageService.send(SENDER_EMAIL, REQUEST))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(messageRepository, never()).save(any());
    }

    @Test
    void sendRejectsUnknownUser() {
        when(rentalRepository.findById(1)).thenReturn(Optional.of(rental(1, owner(1))));
        when(userRepository.findById(2)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> messageService.send(SENDER_EMAIL, REQUEST))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(messageRepository, never()).save(any());
    }

    @Test
    void sendRejectsMessageWrittenOnBehalfOfAnotherUser() {
        when(rentalRepository.findById(1)).thenReturn(Optional.of(rental(1, owner(1))));
        when(userRepository.findById(2)).thenReturn(Optional.of(owner(2)));

        assertThatThrownBy(() -> messageService.send("owner3@test.com", REQUEST))
                .isInstanceOf(ForbiddenException.class);
        verify(messageRepository, never()).save(any());
    }
}
