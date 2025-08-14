package com.example.backend.controller;

import com.example.backend.dto.GoogleAuthRequestDTO;
import com.example.backend.dto.MeResponseDTO;
import com.example.backend.model.User;
import com.example.backend.security.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CookieValue;


@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/google")
    public ResponseEntity<MeResponseDTO> login(@RequestBody GoogleAuthRequestDTO body, HttpServletResponse res) {
        try {
            System.out.println("Received Google auth request");
            User u = authService.verifyGoogleAndLogin(body.idToken(), res);
            System.out.println("Google auth successful for user: " + u.getEmail());
            return ResponseEntity.ok(new MeResponseDTO(u.getId(), u.getEmail(), u.getUsername()));
        } catch (Exception e) {
            System.err.println("Google auth failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse res) {
        authService.logout(res);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponseDTO> getCurrentUser(@CookieValue(name = "APP_AUTH", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(401).build();
        }
        
        try {
            User user = authService.getUserFromToken(token);
            return ResponseEntity.ok(new MeResponseDTO(user.getId(), user.getEmail(), user.getUsername()));
        } catch (Exception e) {
            return ResponseEntity.status(401).build();
        }
    }
}
