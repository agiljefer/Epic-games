package az.developia.epic.games.name.repository;

import az.developia.epic.games.name.entity.AppUser;
import az.developia.epic.games.name.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface GameRepository extends JpaRepository<Game, Long> {

    @Query("""
            SELECT g FROM Game g
            WHERE (:search IS NULL OR LOWER(g.title) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:genre IS NULL OR g.genre = :genre)
              AND (:platform IS NULL OR g.platform = :platform)
              AND (:maxPrice IS NULL OR g.price <= :maxPrice)
              AND g.active = true
            """)
    List<Game> search(
            @Param("search") String search,
            @Param("genre") String genre,
            @Param("platform") String platform,
            @Param("maxPrice") BigDecimal maxPrice
    );

    List<Game> findByDeveloper(AppUser developer);
}

