package com.example.backend.controller;

import com.example.backend.dto.MeResponseDTO;
import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.util.AuthUser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponseDTO> getCurrentUser() {
        Long userId = AuthUser.id();
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return ResponseEntity.ok(new MeResponseDTO(user.getId(), user.getEmail(), user.getUsername()));
    }

}
