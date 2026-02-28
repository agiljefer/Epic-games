package az.developia.epic.games.name.service;

import az.developia.epic.games.name.entity.AppUser;
import az.developia.epic.games.name.entity.Game;
import az.developia.epic.games.name.entity.Role;
import az.developia.epic.games.name.exception.BadRequestException;
import az.developia.epic.games.name.exception.NotFoundException;
import az.developia.epic.games.name.repository.GameRepository;
import az.developia.epic.games.name.request.GameCreateRequest;
import az.developia.epic.games.name.response.GameResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @Transactional
    public GameResponse createGameForCurrentDeveloper(GameCreateRequest request) {
        AppUser current = getCurrentUser();
        if (current.getRole() != Role.DEVELOPER && current.getRole() != Role.PLATFORM_ADMIN) {
            throw new BadRequestException("Yalnız developer və ya admin oyun əlavə edə bilər.");
        }
        Game game = mapToEntity(request);
        game.setDeveloper(current);
        Game saved = gameRepository.save(game);
        return GameResponse.fromEntity(saved);
    }

    @Transactional
    public GameResponse createGameAsAdmin(GameCreateRequest request, AppUser developer) {
        Game game = mapToEntity(request);
        game.setDeveloper(developer);
        Game saved = gameRepository.save(game);
        return GameResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<GameResponse> search(String search, String genre, String platform, BigDecimal maxPrice) {
        List<Game> games = gameRepository.search(
                normalize(search),
                normalize(genre),
                normalize(platform),
                maxPrice
        );
        return games.stream().map(GameResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<GameResponse> findMyGames() {
        AppUser current = getCurrentUser();
        List<Game> games = gameRepository.findByDeveloper(current);
        return games.stream().map(GameResponse::fromEntity).toList();
    }

    @Transactional
    public void deleteByIdAsAdmin(Long id) {
        if (!gameRepository.existsById(id)) {
            throw new NotFoundException("Oyun tapılmadı.");
        }
        gameRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Game getByIdOrThrow(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Oyun tapılmadı."));
    }

    private Game mapToEntity(GameCreateRequest request) {
        if (request.getDiscountPercent() != null && request.getDiscountPercent() < 0) {
            throw new BadRequestException("Endirim faizi mənfi ola bilməz.");
        }
        Game game = new Game();
        game.setTitle(request.getTitle());
        game.setGenre(request.getGenre());
        game.setPlatform(request.getPlatform());
        game.setPrice(request.getPrice());
        game.setDescription(request.getDescription());
        game.setDiscountPercent(request.getDiscountPercent() != null ? request.getDiscountPercent() : 0);
        game.setActive(true);
        return game;
    }

    private String normalize(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private AppUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (principal instanceof AppUser appUser) {
            return appUser;
        }
        throw new IllegalStateException("Cari istifadəçi tapılmadı.");
    }
}

