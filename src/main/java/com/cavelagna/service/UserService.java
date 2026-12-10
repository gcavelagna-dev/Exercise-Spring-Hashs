package com.cavelagna.service;

import com.cavelagna.exception.DuplicateResourceException;
import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.exception.ResourceNotFoundException;
import com.cavelagna.entity.User;
import com.cavelagna.repository.UserRepository;
import com.cavelagna.util.TextUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(User user) {
        if (user == null) {
            throw new InvalidArgumentException("Error: User cannot be null.");
        }

        String normalizedEmail = TextUtil.normalizeEmail(user.getEmail());
        user.setEmail(normalizedEmail);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Error: Email already in use: " + normalizedEmail);
        }

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Page<User> findUsers(String search, Pageable pageable) {
        String cleanSearch = TextUtil.trimToNull(search);
        if (cleanSearch == null) {
            return userRepository.findAll(pageable);
        }
        return userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                cleanSearch,
                cleanSearch,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public User findUserById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidArgumentException("Error: Invalid user ID.");
        }
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Error: User not found with id " + id));
    }

    @Transactional
    public User updateUser(Long id, User updateData) {
        if (updateData == null) {
            throw new InvalidArgumentException("Error: Updated user data cannot be null.");
        }

        if (updateData.getEmail() == null || updateData.getEmail().isBlank()) {
            throw new InvalidArgumentException("Email cannot be blank.");
        }

        User existingUser = findUserById(id);
        String normalizedEmail = TextUtil.normalizeEmail(updateData.getEmail());

        if (!existingUser.getEmail().equals(normalizedEmail) && userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Error: Email already in use.");
        }

        existingUser.setName(updateData.getName());
        existingUser.setEmail(normalizedEmail);
        existingUser.setWage(updateData.getWage());

        return userRepository.save(existingUser);
    }

    @Transactional
    public User applyWageRaise(Long id, BigDecimal percentage) {
        User user = findUserById(id);
        user.increaseWage(percentage);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findUserById(id);
        userRepository.delete(user);
    }

}
