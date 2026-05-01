package com.PG.Stay.Service;

import com.PG.Stay.Entity.User;
import com.PG.Stay.Repository.UserRepository;
import com.PG.Stay.Session.SessionStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    @Autowired private UserRepository userRepo;
    @Autowired private SessionStore sessionStore;

    // BCrypt for password hashing — used standalone, no Spring Security needed
    private final BCryptPasswordEncoder bCrypt = new BCryptPasswordEncoder();

    /** Register a new user. Returns the session token. */
    public Map<String, Object> register(String name, String email, String password,
                                        String role, String phone) {
        if (userRepo.existsByEmail(email)) {
            throw new RuntimeException("Email already registered.");
        }
        if (role.equalsIgnoreCase("ADMIN")) {
            throw new RuntimeException("Cannot register as admin.");
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .password(bCrypt.encode(password))
                .role(role.toUpperCase())
                .phone(phone)
                .build();

        user = userRepo.save(user);
        String token = sessionStore.createSession(user);
        return buildLoginResponse(user, token);
    }

    /** Login. Returns the session token. */
    public Map<String, Object> login(String email, String password) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email or password."));

        if (!bCrypt.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password.");
        }
        if (!user.isActive()) {
            throw new RuntimeException("Your account has been blocked. Contact admin.");
        }

        String token = sessionStore.createSession(user);
        return buildLoginResponse(user, token);
    }

    /** Logout — remove the session */
    public void logout(String token) {
        sessionStore.removeSession(token);
    }

    private Map<String, Object> buildLoginResponse(User user, String token) {
        return Map.of(
                "token",  token,
                "userId", user.getId(),
                "name",   user.getName(),
                "email",  user.getEmail(),
                "role",   user.getRole()
        );
    }
}