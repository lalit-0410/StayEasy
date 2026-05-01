package com.PG.Stay.Controller;

import com.PG.Stay.Service.AuthService;
import com.PG.Stay.Session.SessionStore;
import com.PG.Stay.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AuthController — handles register, login, logout.
 * No Spring Security — just plain REST endpoints.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired private AuthService authService;
    @Autowired private SessionStore sessionStore;

    // POST /api/auth/register
    // Body: { name, email, password, role, phone }
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody Map<String, String> body) {
        try {
            String name     = body.get("name");
            String email    = body.get("email");
            String password = body.get("password");
            String role     = body.getOrDefault("role", "USER");
            String phone    = body.get("phone");

            if (name == null || email == null || password == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("name, email and password are required."));
            }

            Map<String, Object> result = authService.register(name, email, password, role, phone);
            return ResponseEntity.ok(ApiResponse.ok("Registration successful.", result));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // POST /api/auth/login
    // Body: { email, password }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody Map<String, String> body) {
        try {
            String email    = body.get("email");
            String password = body.get("password");

            if (email == null || password == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Email and password are required."));
            }

            Map<String, Object> result = authService.login(email, password);
            return ResponseEntity.ok(ApiResponse.ok("Login successful.", result));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // POST /api/auth/logout
    // Header: X-Auth-Token: <token>
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.logout(token);
        return ResponseEntity.ok(ApiResponse.ok("Logged out.", null));
    }
}