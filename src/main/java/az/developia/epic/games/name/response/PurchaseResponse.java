package az.developia.epic.games.name.response;

import az.developia.epic.games.name.entity.Purchase;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PurchaseResponse {

    private Long id;
    private Long gameId;
    private String gameTitle;
    private BigDecimal pricePaid;
    private LocalDateTime purchasedAt;

    public static PurchaseResponse fromEntity(Purchase purchase) {
        PurchaseResponse dto = new PurchaseResponse();
        dto.id = purchase.getId();
        dto.gameId = purchase.getGame().getId();
        dto.gameTitle = purchase.getGame().getTitle();
        dto.pricePaid = purchase.getPricePaid();
        dto.purchasedAt = purchase.getPurchasedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public Long getGameId() {
        return gameId;
    }

    public String getGameTitle() {
        return gameTitle;
    }

    public BigDecimal getPricePaid() {
        return pricePaid;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }
}

