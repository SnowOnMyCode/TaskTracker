package com.lek.tasktracker.controller;
import com.lek.tasktracker.entity.User;
import com.lek.tasktracker.dto.CreateUserRequest;
import com.lek.tasktracker.dto.UserResponse;
import com.lek.tasktracker.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;      //per @Tag annotations per endpoint description
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/users")

@Tag(name = "Users", description = "Operations for managing users")

public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @Operation(summary = "Create a new user",
            description = "Registers a user with a unique username and email")
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request){
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(request.password());

        User saved = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @Operation(summary = "Get a user",
            description = "Returns a user with a specific ID")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id){
        User user = userService.getUserById(id);
        return ResponseEntity.ok(toResponse(user));

    }
    @GetMapping
    public Page<UserResponse> getAllUsers(Pageable pageable){
        return userService.getAllUsers(pageable).map(this::toResponse);
    }

    private UserResponse toResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
