package com.jhonmhergaco.smartpark;

import com.jhonmhergaco.smartpark.entity.User;
import com.jhonmhergaco.smartpark.repository.UserRepository;
import com.jhonmhergaco.smartpark.service.CustomerUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CustomerUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomerUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_shouldReturnUserDetails_whenUserExists() {

        // given
        User user = new User();
        user.setUsername("john");
        user.setPassword("password123");
        user.setRole("ADMIN");

        Mockito.when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        // when
        UserDetails result = userDetailsService.loadUserByUsername("john");

        // then
        assertEquals("john", result.getUsername());
        assertEquals("password123", result.getPassword());
        assertTrue(result.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void loadUserByUsername_shouldThrowException_whenUserNotFound() {

        // given
        Mockito.when(userRepository.findByUsername("john"))
                .thenReturn(Optional.empty());

        // when + then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userDetailsService.loadUserByUsername("john"));

        assertEquals("User not found", ex.getMessage());
    }
}
