package com.lek.tasktracker.service;

import com.lek.tasktracker.entity.User;
import com.lek.tasktracker.exception.DuplicateResourceException;
import com.lek.tasktracker.exception.ResourceNotFoundException;
import com.lek.tasktracker.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public User createUser(User user){
        if (userRepository.existsByUsername(user.getUsername())){
            throw new DuplicateResourceException("Username " + user.getUsername() + " already taken.");
        }
        if (userRepository.existsByEmail(user.getEmail())){
            throw new DuplicateResourceException("There already exists an account with this email!");
        }
        return userRepository.save(user);   //kjo thrret metoden save()(INSERT INTO) implicit defined te JpaRepository
    }

    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found!"));
    }
    public Page<User> getAllUsers(Pageable pageable){
        return userRepository.findAll(pageable);
    }
}
