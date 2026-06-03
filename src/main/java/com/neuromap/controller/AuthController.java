package com.neuromap.controller;

import com.neuromap.model.AppUser;
import com.neuromap.security.JwtService;
import com.neuromap.service.UserService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(UserService userService, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@RequestBody RegisterRequest request) {
        AppUser user = userService.register(request.username(), request.email(), request.password());
        String token = jwtService.generateToken(user.getUsername());
        return Map.of("username", user.getUsername(), "email", user.getEmail(), "token", token);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        String token = jwtService.generateToken(request.username());
        return Map.of("token", token, "username", request.username());
    }

    @GetMapping("/me")
    public Map<String, Object> me(Principal principal) {
        if (principal == null) return Map.of("authenticated", false);
        return Map.of("authenticated", true, "username", principal.getName());
    }

    public record RegisterRequest(@NotBlank String username, @Email @NotBlank String email, @NotBlank String password) {}
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
}