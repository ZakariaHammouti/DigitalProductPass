package org.dpp.backend.user;

import org.dpp.backend.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserService userService = new UserService(userRepository);

    @Test
    void getUserByUsername_returnsUser_whenUserExists() {
        AppUser maker = AppUser.builder()
                .id("u1")
                .username("maker")
                .company("PowerCell GmbH")
                .build();
        when(userRepository.findByUsername("maker")).thenReturn(Optional.of(maker));

        AppUser result = userService.getUserByUsername("maker");

        assertThat(result).isEqualTo(maker);
    }

    @Test
    void getUserByUsername_throws_whenUserDoesNotExist() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByUsername("unknown"))
                .isInstanceOf(UserNotFoundException.class);
    }
}
