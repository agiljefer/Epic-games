package az.developia.epic.games.name.response;

import az.developia.epic.games.name.entity.Game;

import java.math.BigDecimal;

public class GameResponse {

    private Long id;
    private String title;
    private String genre;
    private String platform;
    private BigDecimal price;
    private Integer discountPercent;
    private Boolean active;
    private String description;
    private String developerName;

    public static GameResponse fromEntity(Game game) {
        GameResponse dto = new GameResponse();
        dto.id = game.getId();
        dto.title = game.getTitle();
        dto.genre = game.getGenre();
        dto.platform = game.getPlatform();
        dto.price = game.getPrice();
        dto.discountPercent = game.getDiscountPercent();
        dto.active = game.getActive();
        dto.description = game.getDescription();
        dto.developerName = game.getDeveloper() != null ? game.getDeveloper().getUsername() : null;
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getPlatform() {
        return platform;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getDiscountPercent() {
        return discountPercent;
    }

    public Boolean getActive() {
        return active;
    }

    public String getDescription() {
        return description;
    }

    public String getDeveloperName() {
        return developerName;
    }
}

