package com.BlogPostApplication.BlogApplication.ApiController;

import com.BlogPostApplication.BlogApplication.Entities.User;
import com.BlogPostApplication.BlogApplication.Repository.UserRepository;
import com.BlogPostApplication.BlogApplication.SecurityJwt.JwtUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserRestController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/api/auth/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()) != null) {
            return ResponseEntity.status(400).body("{\"error\":\"Email already exists\"}");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("ROLE_AUTHOR");
        }

        userRepository.save(user);
        return ResponseEntity.status(201).body("{\"message\":\"User registered successfully\"}");
    }


    @PostMapping("/api/auth/login")
    public ResponseEntity<?> loginUser(@RequestBody User user) {
        System.out.println("Here in login");

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            user.getPassword()
                    )
            );

            String token = jwtUtils.generateToken(user.getEmail());

            return ResponseEntity.ok("{\"token\":\"" + token + "\"}");
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body("{\"error\":\"Invalid email or password\"}");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("{\"error\":\"Something went wrong\"}");
        }
    }
}
