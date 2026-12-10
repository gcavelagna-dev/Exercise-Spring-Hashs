package com.cavelagna.controller;

import com.cavelagna.dto.UserRequest;
import com.cavelagna.dto.UserResponse;
import com.cavelagna.entity.User;
import com.cavelagna.service.UserService;
import com.cavelagna.util.TextUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

@Validated
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Create a new user", description = "Creates a user with normalized email and returns HTTP 201 with the Location header.")
    @ApiResponse(responseCode = "201", description = "User created successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid input or validation error.")
    @ApiResponse(responseCode = "409", description = "Email already in use.")
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        User created = userService.createUser(toEntity(userRequest));

        URI location = ServletUriComponentsBuilder.
                fromCurrentRequest().path("/{id}").buildAndExpand(created.getId()).toUri();

        return ResponseEntity.created(location).body(UserResponse.from(created));
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers(@RequestParam(required = false) String search, @PageableDefault(size = 10, sort = "id")Pageable pageable) {
        Page<UserResponse> page = userService.findUsers(search, pageable).map(UserResponse::from);
        return ResponseEntity.ok(page);

    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(UserResponse.from(userService.findUserById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable @Positive Long id, @Valid @RequestBody UserRequest userRequest) {
        User updated = userService.updateUser(id, toEntity(userRequest));
        return ResponseEntity.ok(UserResponse.from(updated));
    }

    @PatchMapping("/{id}/wage-raise")
    public ResponseEntity<UserResponse> applyWageRaise(@PathVariable @Positive Long id, @RequestParam @Positive
            (message = "Percentage must be greater than zero") BigDecimal percentage) {
        User updated = userService.applyWageRaise(id, percentage);
        return ResponseEntity.ok(UserResponse.from(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private User toEntity(UserRequest userRequest) {
        String cleanName = userRequest.name() == null ? null : userRequest.name().trim();
        String normalizedEmail = TextUtil.normalizeEmail(userRequest.email());
        return new User(userRequest.wage(), cleanName, normalizedEmail);
    }

}
