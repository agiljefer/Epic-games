package az.developia.epic.games.name.controller;

import az.developia.epic.games.name.request.LoginRequest;
import az.developia.epic.games.name.request.RegisterRequest;
import az.developia.epic.games.name.response.ApiResponse;
import az.developia.epic.games.name.response.UserResponse;
import az.developia.epic.games.name.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse created = authService.register(request);
        String message = created.getRole().name().equals("PLATFORM_ADMIN")
                ? "Platform yaradıldı və PLATFORM_ADMIN hesabı açıldı."
                : "İstifadəçi uğurla qeydiyyatdan keçdi (PLAYER).";
        return ResponseEntity.ok(ApiResponse.ok(message, created));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponse>> login(@Valid @RequestBody LoginRequest request) {
        UserResponse user = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Giriş uğurludur.", user));
    }
}

