package az.developia.epic.games.name.service;

import az.developia.epic.games.name.entity.AppUser;
import az.developia.epic.games.name.entity.Game;
import az.developia.epic.games.name.entity.Role;
import az.developia.epic.games.name.entity.Purchase;
import az.developia.epic.games.name.exception.BadRequestException;
import az.developia.epic.games.name.repository.PurchaseRepository;
import az.developia.epic.games.name.request.PurchaseRequest;
import az.developia.epic.games.name.response.PurchaseResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final GameService gameService;

    public PurchaseService(PurchaseRepository purchaseRepository, GameService gameService) {
        this.purchaseRepository = purchaseRepository;
        this.gameService = gameService;
    }

    @Transactional
    public PurchaseResponse purchase(PurchaseRequest request) {
        AppUser current = getCurrentUser();
        if (current.getRole() != Role.PLAYER) {
            throw new BadRequestException("Yalnız PLAYER rolu ilə alış etmək olar.");
        }

        Game game = gameService.getByIdOrThrow(request.getGameId());
        if (!Boolean.TRUE.equals(game.getActive())) {
            throw new BadRequestException("Bu oyun aktiv deyil.");
        }

        BigDecimal price = game.getPrice();
        if (game.getDiscountPercent() != null && game.getDiscountPercent() > 0) {
            BigDecimal discount = price
                    .multiply(BigDecimal.valueOf(game.getDiscountPercent()))
                    .divide(BigDecimal.valueOf(100));
            price = price.subtract(discount);
        }

        Purchase purchase = new Purchase(current, game, price);
        Purchase saved = purchaseRepository.save(purchase);
        return PurchaseResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<PurchaseResponse> myPurchases() {
        AppUser current = getCurrentUser();
        List<Purchase> purchases = purchaseRepository.findByPlayerOrderByPurchasedAtDesc(current);
        return purchases.stream().map(PurchaseResponse::fromEntity).toList();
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

