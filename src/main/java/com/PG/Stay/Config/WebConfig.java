package com.PG.Stay.Config;

import com.PG.Stay.Entity.User;
import com.PG.Stay.Repository.UserRepository;
import com.PG.Stay.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.config.annotation.*;

/**
 * WebConfig — CORS + static file serving + admin seeding.
 *
 * CORS is set globally here so even OPTIONS preflight requests
 * from the browser are handled without errors.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Autowired
    private UserRepository userRepo;

    /** Serve uploaded images at http://localhost:8080/uploads/<filename> */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }

    /**
     * Allow all origins and headers.
     * This lets a frontend served on any port (3000, 5500, etc.)
     * call the backend on 8080 without CORS errors.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")           // covers /api/**, /uploads/**
                .allowedOriginPatterns("*")  // any origin in dev
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .exposedHeaders("*")
                .allowCredentials(false)     // must be false when origin is "*"
                .maxAge(3600);
    }

    /** Auto-create the default admin account on first startup. */
    @EventListener(ApplicationReadyEvent.class)
    public void seedAdmin() {
        if (!userRepo.existsByEmail("admin@stayeasy.com")) {
            User admin = User.builder()
                    .name("Admin")
                    .email("admin@stayeasy.com")
                    .password(new BCryptPasswordEncoder().encode("admin123"))
                    .role("ADMIN")
                    .active(true)
                    .build();
            userRepo.save(admin);
            System.out.println("✅ Default admin created: admin@stayeasy.com / admin123");
        }
    }

    // ── Global exception handler ─────────────────────────────
    // Catches any unhandled exception and returns a clean JSON error
    // instead of a Spring HTML error page (which the frontend can't parse).
    @RestControllerAdvice
    static class GlobalErrorHandler {
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse> handle(Exception e) {
            System.err.println("❌ Unhandled error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Server error: " + e.getMessage()));
        }
    }
}