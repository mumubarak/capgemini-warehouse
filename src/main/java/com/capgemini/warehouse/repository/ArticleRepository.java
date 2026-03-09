package com.capgemini.warehouse.repository;

import com.capgemini.warehouse.model.Article;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
  Optional<Article> findByArtId(String artId);

  /**
   * Atomically decrement stock by :amount only when the current stock is >= :amount. This executes
   * a single DB update and returns the number of rows updated (0 or 1). Using a DB-side update
   * avoids the read-modify-write race between separate transactions and is the recommended approach
   * for multi-instance deployments.
   */
  @Modifying
  @Query(
      "update Article a set a.stock = a.stock - :amount where a.artId = :artId and a.stock >= :amount")
  int decrementStock(@Param("artId") String artId, @Param("amount") int amount);
}
