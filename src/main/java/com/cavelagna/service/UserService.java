package com.cavelagna.service;

import com.cavelagna.model.User;
import com.cavelagna.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Error: User cannot be null.");
        }
        String normalizedEmail = user.getEmail().trim().toLowerCase();
        user.setEmail(normalizedEmail);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Error: Email already in use.");
        }
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findUserById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Error: Invalid user ID.");
        }
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Error: User not found with id \" + id"));
    }

    @Transactional
    public User updateUser(Long id, User updateData) {
        if (updateData == null) {
            throw new IllegalArgumentException("Error: Updated user data cannot be null.");
        }

        User existingUser = findUserById(id);

        String normalizedEmail = updateData.getEmail().trim().toLowerCase();

        if (!existingUser.getEmail().equals(normalizedEmail) && userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Error: Email already in use.");
        }

        existingUser.setName(updateData.getName());
        existingUser.setEmail(normalizedEmail);
        existingUser.setWage(updateData.getWage());

        return userRepository.save(existingUser);
    }

    @Transactional
    public User applyWageRaise(Long id, BigDecimal percentage) {
        if (percentage == null || percentage.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Error: Raise percentage must be greater than zero.");
        }
        User user = findUserById(id);
        BigDecimal multiplier = BigDecimal.ONE.add(percentage.divide(BigDecimal.valueOf(100)));
        BigDecimal newWage = percentage.multiply(multiplier);
        user.setWage(newWage);

        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findUserById(id);
        userRepository.delete(user);
    }

}
