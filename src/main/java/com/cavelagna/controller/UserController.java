package com.cavelagna.controller;

import com.cavelagna.dto.UserRequest;
import com.cavelagna.dto.UserResponse;
import com.cavelagna.entity.User;
import com.cavelagna.service.UserService;
import com.cavelagna.util.TextUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Users", description = "Endpoints for user management, search, pagination, and wage raises.")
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


    @Operation(summary = "List users with pagination and optional search", description = "Returns a paginated list of users, optionally filtered by search term.")
    @ApiResponse(responseCode = "200", description = "Users page retrieved successfully.")
    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers(
            @Parameter(description = "Optional filter by name or email", example = "Giovanni")
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<UserResponse> page = userService.findUsers(search, pageable).map(UserResponse::from);
        return ResponseEntity.ok(page);

    }


    @Operation(summary = "Get user by ID", description =
            "Returns a single user by its ID or HTTP 404 if not found.")
    @ApiResponse(responseCode = "200", description = "User found.")
    @ApiResponse(responseCode = "400", description = "Invalid ID parameter.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(UserResponse.from(userService.findUserById(id)));
    }


    @Operation(summary = "Update user by ID", description =
            "Updates name, email, and wage of an existing user.")
    @ApiResponse(responseCode = "200", description = "User updated successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid input, validation error, or invalid ID.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @ApiResponse(responseCode = "409", description = "Email already in use.")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable @Positive Long id, @Valid @RequestBody UserRequest userRequest) {
        User updated = userService.updateUser(id, toEntity(userRequest));
        return ResponseEntity.ok(UserResponse.from(updated));
    }


    @Operation(summary = "Apply percentage wage raise", description =
            "Increases the user's wage by a positive percentage.")
    @ApiResponse(responseCode = "200", description = "Wage updated successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid percentage or ID.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @PatchMapping("/{id}/wage-raise")
    public ResponseEntity<UserResponse> applyWageRaise(
            @Parameter(description = "Target user ID", example = "1")
            @PathVariable @Positive Long id,
            @Parameter(description = "Raise percentage (e.g., 10 for 10%)", example = "10.0")
            @RequestParam @Positive(message = "Percentage must be greater than zero") BigDecimal percentage) {
        User updated = userService.applyWageRaise(id, percentage);
        return ResponseEntity.ok(UserResponse.from(updated));
    }


    @Operation(
            summary = "Delete user by ID", description =
            "Deletes a user by ID and returns HTTP 204 No Content.")
    @ApiResponse(responseCode = "204", description = "User deleted successfully.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable @Positive Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }


    private User toEntity(UserRequest userRequest) {
        String cleanName = userRequest.name() == null ? null : userRequest.name().trim();
        String normalizedEmail = TextUtil.normalizeEmail(userRequest.email());
        return new User(userRequest.wage(), cleanName, normalizedEmail);
    }

}
