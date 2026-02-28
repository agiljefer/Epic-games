package az.developia.epic.games.name.service;

import az.developia.epic.games.name.entity.AppUser;
import az.developia.epic.games.name.entity.Role;
import az.developia.epic.games.name.exception.BadRequestException;
import az.developia.epic.games.name.repository.AppUserRepository;
import az.developia.epic.games.name.request.LoginRequest;
import az.developia.epic.games.name.request.RegisterRequest;
import az.developia.epic.games.name.response.UserResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(AppUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Bu istifadəçi adı artıq mövcuddur.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Bu email artıq istifadə olunur.");
        }

        Role role = userRepository.existsByRole(Role.PLATFORM_ADMIN)
                ? Role.PLAYER
                : Role.PLATFORM_ADMIN;

        AppUser user = new AppUser(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                role
        );

        AppUser saved = userRepository.save(user);
        return UserResponse.fromEntity(saved);
    }

    public UserResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        AppUser user = (AppUser) authentication.getPrincipal();
        return UserResponse.fromEntity(user);
    }
}

