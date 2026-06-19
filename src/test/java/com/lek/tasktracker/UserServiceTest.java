package com.lek.tasktracker;

import com.lek.tasktracker.entity.User;
import com.lek.tasktracker.exception.DuplicateResourceException;
import com.lek.tasktracker.exception.ResourceNotFoundException;
import com.lek.tasktracker.repository.UserRepository;
import com.lek.tasktracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserById_whenMissing_throwsNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void createUser_whenUsernameTaken_throwsDuplicate_andDoesNotSave() {
        User user = new User();
        user.setUsername("lek");
        user.setEmail("lek@example.com");
        when(userRepository.existsByUsername("lek")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.createUser(user));
        verify(userRepository, never()).save(any());
    }
}