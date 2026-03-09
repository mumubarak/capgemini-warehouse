package com.capgemini.warehouse.service.impl;

import com.capgemini.warehouse.model.Article;
import com.capgemini.warehouse.repository.ArticleRepository;
import com.capgemini.warehouse.service.ArticleService;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Concurrency strategy:
 *
 * <ul>
 *   <li>Stock decrements are executed by a single JPQL update that subtracts the requested amount
 *       only when the current stock is greater than or equal to the requested amount. The update
 *       returns the number of affected rows (1 == success, 0 == not enough stock).
 *   <li>An optimistic locking {@code @Version} column is present on the {@link Article} entity to
 *       detect concurrent modifications originating from other transactional operations. This is a
 *       safety net; the primary atomicity guarantee for sells is provided by the DB-side update in
 *       {@code decrementStock(...)}.
 *   <li>All modifications occur inside a Spring-managed transaction so they are committed or rolled
 *       back as a single unit. {@link SalesServiceImpl} relies on this service to perform the
 *       actual atomic decrements.
 * </ul>
 */
@Service
@Profile("!test")
public class ArticleServiceImpl implements ArticleService {
  private final ArticleRepository articleRepository;

  public ArticleServiceImpl(ArticleRepository articleRepository) {
    this.articleRepository = articleRepository;
  }

  public Optional<Article> findArticleByArtId(String artId) {
    return articleRepository.findByArtId(artId);
  }

  @Override
  public Optional<Integer> getStock(String artId) {
    return findArticleByArtId(artId).map(Article::getStock);
  }

  /**
   * Atomically decrement the requested amount from the given article using a DB-side update. The
   * underlying repository method executes an update of the form:
   *
   * <pre>
   * update Article a set a.stock = a.stock - :amount where a.articleId = :articleId and a.stock >= :amount
   * </pre>
   *
   * which returns the number of rows affected. The method returns true when the update succeeded
   *
   * @param articleId the article identifier
   * @param amount the amount to consume (must be positive)
   * @return true if the consumption succeeded, false otherwise
   */
  @Override
  @Transactional
  public boolean consumeArticle(String articleId, int amount) {

    if (amount <= 0) {
      return true;
    }

    int updatedRows = articleRepository.decrementStock(articleId, amount);

    if (updatedRows == 0) {
      throw new IllegalStateException("Insufficient stock or article not found: " + articleId);
    }

    return true;
  }
}
