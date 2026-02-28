package az.developia.epic.games.name.request;

import jakarta.validation.constraints.NotNull;

public class PurchaseRequest {

    @NotNull
    private Long gameId;

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }
}

