package az.developia.epic.games.name.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchases")
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private AppUser player;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id")
    private Game game;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePaid;

    @Column(nullable = false, updatable = false)
    private LocalDateTime purchasedAt;

    protected Purchase() {
    }

    public Purchase(AppUser player, Game game, BigDecimal pricePaid) {
        this.player = player;
        this.game = game;
        this.pricePaid = pricePaid;
        this.purchasedAt = LocalDateTime.now();
    }

    @PrePersist
    public void onCreate() {
        if (purchasedAt == null) {
            purchasedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public AppUser getPlayer() {
        return player;
    }

    public Game getGame() {
        return game;
    }

    public BigDecimal getPricePaid() {
        return pricePaid;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }
}

