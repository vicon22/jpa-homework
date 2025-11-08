package com.eveiled.service;

import com.eveiled.exception.ResourceNotFoundException;
import com.eveiled.model.User;
import com.eveiled.model.UserRole;
import com.eveiled.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String name, String email, UserRole role, String phoneNumber) {
        logger.debug("Creating user with email: {}", email);
        if (userRepository.existsByEmail(email)) {
            logger.warn("Attempt to create user with existing email: {}", email);
            throw new IllegalArgumentException("User with email " + email + " already exists");
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setPhoneNumber(phoneNumber);
        User saved = userRepository.save(user);
        logger.info("User created with id: {}", saved.getId());
        return saved;
    }

    public Optional<User> getUserById(Long id) {
        logger.debug("Getting user by id: {}", id);
        return userRepository.findById(id);
    }

    public Optional<User> getUserByEmail(String email) {
        logger.debug("Getting user by email: {}", email);
        return userRepository.findByEmail(email);
    }

    public List<User> getUsersByRole(UserRole role) {
        logger.debug("Getting users by role: {}", role);
        return userRepository.findByRole(role);
    }

    public List<User> getAllUsers() {
        logger.debug("Getting all users");
        return userRepository.findAll();
    }

    public User updateUser(Long id, String name, String email, String phoneNumber) {
        logger.debug("Updating user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setName(name);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        User saved = userRepository.save(user);
        logger.info("User updated with id: {}", saved.getId());
        return saved;
    }

    public void deleteUser(Long id) {
        logger.debug("Deleting user with id: {}", id);
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        logger.info("User deleted with id: {}", id);
    }
}

