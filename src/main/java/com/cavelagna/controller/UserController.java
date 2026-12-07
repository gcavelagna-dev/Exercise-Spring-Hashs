package com.cavelagna.controller;

import com.cavelagna.dto.UserRequest;
import com.cavelagna.model.User;
import com.cavelagna.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody UserRequest userRequest) {
        User created = userService.createUser(toEntity(userRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest userRequest) {
        User updated = userService.updateUser(id, toEntity(userRequest));
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/wage-raise")
    public ResponseEntity<User> applyWageRaise(@PathVariable Long id, @RequestParam BigDecimal percentage) {
        User updated = userService.applyWageRaise(id, percentage);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<User> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private User toEntity(UserRequest userRequest){
        return new User(
                userRequest.wage(),
                userRequest.name().trim(),
                userRequest.email().trim().toLowerCase()
        );
    }

}
