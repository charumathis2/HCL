
package com.farmersmarket.authservice.service;

import com.farmersmarket.authservice.entity.User;
import com.farmersmarket.authservice.exception.DuplicateResourceException;
import com.farmersmarket.authservice.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.ArgumentCaptor;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);

        userService = new UserService(
                userRepository,
                passwordEncoder
        );
    }

    @Test
    void registerUserSuccessfully() {

        User user = new User();
        user.setEmail("farmer@gmail.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.registerUser(user);

        assertNotNull(result);
        assertEquals("farmer@gmail.com", result.getEmail());
        assertEquals("hashedPassword", result.getPassword());

        verify(userRepository).save(any(User.class));

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        assertEquals(
                "hashedPassword",
                captor.getValue().getPassword()
        );
    }

    @Test
    void registerUserWithDuplicateEmailThrowsException() {

        User user = new User();
        user.setEmail("farmer@gmail.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.registerUser(user)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void loginUserSuccessfully() {

        User user = new User();
        user.setEmail("farmer@gmail.com");
        user.setPassword("hashedPassword");

        when(userRepository.findByEmail("farmer@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "hashedPassword"
        )).thenReturn(true);

        User result = userService.loginUser(
                "farmer@gmail.com",
                "password123"
        );

        assertNotNull(result);
        assertEquals("farmer@gmail.com", result.getEmail());

        verify(passwordEncoder).matches(
                "password123",
                "hashedPassword"
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"wrongPassword", "incorrect123", ""})
    void loginUserWithIncorrectPasswordThrowsException(
            String password
    ) {

        User user = new User();
        user.setEmail("farmer@gmail.com");
        user.setPassword("hashedPassword");

        when(userRepository.findByEmail("farmer@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                password,
                "hashedPassword"
        )).thenReturn(false);

        assertThrows(
                RuntimeException.class,
                () -> userService.loginUser(
                        "farmer@gmail.com",
                        password
                )
        );
    }

    @Test
    void loginUserWithUnknownEmailThrowsException() {

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> userService.loginUser(
                        "unknown@gmail.com",
                        "password123"
                )
        );
    }

    @Test
    void findUserByEmailSuccessfully() {

        User user = new User();
        user.setEmail("farmer@gmail.com");

        when(userRepository.findByEmail("farmer@gmail.com"))
                .thenReturn(Optional.of(user));

        User result = userService.findByEmail("farmer@gmail.com");

        assertNotNull(result);
        assertEquals("farmer@gmail.com", result.getEmail());
    }

    @Test
    void findUserByUnknownEmailThrowsException() {

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> userService.findByEmail("unknown@gmail.com")
        );
    }
}
