package com.openclassrooms.chatop.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.entity.User;
import com.openclassrooms.chatop.exception.InvalidCredentialsException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.mapper.UserMapper;
import com.openclassrooms.chatop.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, new UserMapper());
    }

    @Test
    void getCurrentUserReturnsTheUserWithoutItsPassword() {
        User user = new User();
        user.setId(1);
        user.setName("Test TEST");
        user.setEmail("test@test.com");
        user.setPassword("hash");
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));

        UserResponse response = userService.getCurrentUser("test@test.com");

        assertThat(response.id()).isEqualTo(1);
        assertThat(response.name()).isEqualTo("Test TEST");
        assertThat(response.email()).isEqualTo("test@test.com");
    }

    @Test
    void getCurrentUserRejectsUnknownEmail() {
        when(userRepository.findByEmail("ghost@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getCurrentUser("ghost@test.com"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void getByIdReturnsTheUser() {
        User user = new User();
        user.setId(2);
        user.setName("Owner Name");
        user.setEmail("owner@test.com");
        when(userRepository.findById(2)).thenReturn(Optional.of(user));

        UserResponse response = userService.getById(2);

        assertThat(response.id()).isEqualTo(2);
        assertThat(response.name()).isEqualTo("Owner Name");
    }

    @Test
    void getByIdRejectsUnknownId() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(99)).isInstanceOf(ResourceNotFoundException.class);
    }
}
