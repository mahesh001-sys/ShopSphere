
package com.shopsphere.auth;

import com.shopsphere.security.JwtService;

import com.shopsphere.common.exception.DuplicateResourceException;
import com.shopsphere.common.exception.InvalidCredentialsException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerShouldCreateCustomerWithEncodedPassword() {

        RegisterRequest request = new RegisterRequest();
        request.setFullName("  Mahesh Kumar  ");
        request.setEmail("  MAHESH@GMAIL.COM  ");
        request.setPassword("password123");

        when(userRepository.existsByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User savedUser = invocation.getArgument(0);
                    savedUser.setId(10L);
                    return savedUser;
                });

        when(jwtService.generateToken(any(User.class)))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals(10L, savedUser.getId());
        assertEquals("Mahesh Kumar", savedUser.getFullName());
        assertEquals("mahesh@gmail.com", savedUser.getEmail());
        assertEquals("encoded-password", savedUser.getPassword());
        assertEquals(Role.CUSTOMER, savedUser.getRole());
        assertTrue(savedUser.getActive());

        assertEquals("test-jwt-token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(86400000, response.getExpiresIn());
        assertEquals(10L, response.getUserId());
        assertEquals("Mahesh Kumar", response.getFullName());
        assertEquals("mahesh@gmail.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());

        verify(passwordEncoder).encode("password123");
        verify(jwtService).generateToken(savedUser);
    }

    @Test
    void registerShouldRejectDuplicateEmail() {

        RegisterRequest request = new RegisterRequest();
        request.setFullName("Mahesh Kumar");
        request.setEmail(" MAHESH@GMAIL.COM ");
        request.setPassword("password123");

        when(userRepository.existsByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void loginShouldReturnAuthResponseForValidCredentials() {

        LoginRequest request = new LoginRequest();
        request.setEmail("  MAHESH@GMAIL.COM  ");
        request.setPassword("password123");

        User user = createActiveUser();

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "encoded-password"
        )).thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("test-jwt-token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(86400000, response.getExpiresIn());
        assertEquals(10L, response.getUserId());
        assertEquals("Mahesh Kumar", response.getFullName());
        assertEquals("mahesh@gmail.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());

        verify(userRepository).findByEmailIgnoreCase("mahesh@gmail.com");
        verify(passwordEncoder).matches(
                "password123",
                "encoded-password"
        );
        verify(jwtService).generateToken(user);
    }

    @Test
    void loginShouldRejectUnknownEmail() {

        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@gmail.com");
        request.setPassword("password123");

        when(userRepository.findByEmailIgnoreCase("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void loginShouldRejectInactiveUser() {

        LoginRequest request = new LoginRequest();
        request.setEmail("mahesh@gmail.com");
        request.setPassword("password123");

        User user = createActiveUser();
        user.setActive(false);

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        verifyNoInteractions(jwtService);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void loginShouldRejectIncorrectPassword() {

        LoginRequest request = new LoginRequest();
        request.setEmail("mahesh@gmail.com");
        request.setPassword("wrong-password");

        User user = createActiveUser();

        when(userRepository.findByEmailIgnoreCase("mahesh@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrong-password",
                "encoded-password"
        )).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        verify(passwordEncoder).matches(
                "wrong-password",
                "encoded-password"
        );

        verifyNoInteractions(jwtService);
    }

    private User createActiveUser() {

        User user = new User();

        user.setId(10L);
        user.setFullName("Mahesh Kumar");
        user.setEmail("mahesh@gmail.com");
        user.setPassword("encoded-password");
        user.setRole(Role.CUSTOMER);
        user.setActive(true);

        return user;
    }
}
