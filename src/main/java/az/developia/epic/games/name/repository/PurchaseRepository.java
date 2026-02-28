package az.developia.epic.games.name.repository;

import az.developia.epic.games.name.entity.AppUser;
import az.developia.epic.games.name.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    List<Purchase> findByPlayerOrderByPurchasedAtDesc(AppUser player);
}

