package az.developia.epic.games.name.controller;

import az.developia.epic.games.name.request.GameCreateRequest;
import az.developia.epic.games.name.request.PurchaseRequest;
import az.developia.epic.games.name.response.ApiResponse;
import az.developia.epic.games.name.response.GameResponse;
import az.developia.epic.games.name.response.PurchaseResponse;
import az.developia.epic.games.name.service.GameService;
import az.developia.epic.games.name.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class GameController {

    private final GameService gameService;
    private final PurchaseService purchaseService;

    public GameController(GameService gameService, PurchaseService purchaseService) {
        this.gameService = gameService;
        this.purchaseService = purchaseService;
    }

    @GetMapping("/games")
    public ResponseEntity<ApiResponse<List<GameResponse>>> searchGames(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) BigDecimal maxPrice
    ) {
        List<GameResponse> games = gameService.search(search, genre, platform, maxPrice);
        return ResponseEntity.ok(ApiResponse.ok("Oyun siyahısı", games));
    }

    @PreAuthorize("hasRole('DEVELOPER') or hasRole('PLATFORM_ADMIN')")
    @PostMapping("/developer/games")
    public ResponseEntity<ApiResponse<GameResponse>> createGameAsDeveloper(
            @Valid @RequestBody GameCreateRequest request
    ) {
        GameResponse created = gameService.createGameForCurrentDeveloper(request);
        return ResponseEntity.ok(ApiResponse.ok("Oyun əlavə edildi.", created));
    }

    @PreAuthorize("hasRole('PLAYER')")
    @PostMapping("/player/purchases")
    public ResponseEntity<ApiResponse<PurchaseResponse>> purchase(
            @Valid @RequestBody PurchaseRequest request
    ) {
        PurchaseResponse purchase = purchaseService.purchase(request);
        return ResponseEntity.ok(ApiResponse.ok("Ödəniş simulyasiyası uğurlu oldu.", purchase));
    }

    @PreAuthorize("hasRole('PLAYER')")
    @GetMapping("/player/purchases")
    public ResponseEntity<ApiResponse<List<PurchaseResponse>>> myPurchases() {
        List<PurchaseResponse> purchases = purchaseService.myPurchases();
        return ResponseEntity.ok(ApiResponse.ok("Alış tarixçəsi", purchases));
    }

    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @DeleteMapping("/admin/games/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGame(@PathVariable Long id) {
        gameService.deleteByIdAsAdmin(id);
        return ResponseEntity.ok(ApiResponse.ok("Oyun silindi.", null));
    }
}

