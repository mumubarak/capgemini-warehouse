package com.capgemini.warehouse.service.impl;

import com.capgemini.warehouse.exception.InsufficientStockException;
import com.capgemini.warehouse.exception.ResourceNotFoundException;
import com.capgemini.warehouse.model.Product;
import com.capgemini.warehouse.model.ProductArticle;
import com.capgemini.warehouse.service.ArticleService;
import com.capgemini.warehouse.service.SalesService;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalesServiceImpl implements SalesService {

  private static final Logger log = LoggerFactory.getLogger(SalesServiceImpl.class);

  private final ProductServiceImpl productService;
  private final ArticleService articleService;

  public SalesServiceImpl(ProductServiceImpl productService, ArticleService articleService) {
    this.productService = productService;
    this.articleService = articleService;
  }

  @Override
  @Transactional
  public void sellProduct(Long productId, int quantity) {

    try {
      validateQuantity(quantity);

      Product product = getProduct(productId);
      validateProductAvailability(product, quantity);

      Map<String, Integer> requiredArticles = calculateRequiredArticles(product, quantity);

      validateArticleStock(requiredArticles);
      consumeArticles(requiredArticles);

      log.info("Sale completed successfully");

    } finally {
      MDC.clear();
    }
  }

  private void validateQuantity(int quantity) {
    if (quantity <= 0) {
      log.warn("Invalid quantity {}", quantity);
      throw new IllegalArgumentException("Quantity must be greater than zero");
    }
  }

  private Product getProduct(Long productId) {
    return productService
        .getProductById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
  }

  private void validateProductAvailability(Product product, int quantity) {

    int available = productService.calculateAvailability(product);

    if (available < quantity) {
      throw new InsufficientStockException(
          "Requested " + quantity + " but only " + available + " available");
    }
  }

  private Map<String, Integer> calculateRequiredArticles(Product product, int quantity) {

    Map<String, Integer> required = new HashMap<>();

    for (ProductArticle component : product.getComponents()) {

      int amount = component.getAmount() * quantity;

      required.merge(component.getArtId(), amount, Integer::sum);
    }

    log.debug("Required articles: {}", required);

    return required;
  }

  private void validateArticleStock(Map<String, Integer> requiredArticles) {

    for (Map.Entry<String, Integer> entry : requiredArticles.entrySet()) {

      String articleId = entry.getKey();
      int required = entry.getValue();

      int stock =
          articleService
              .getStock(articleId)
              .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + articleId));

      if (stock < required) {
        throw new InsufficientStockException(
            "Insufficient stock for article "
                + articleId
                + ". Required: "
                + required
                + ", Available: "
                + stock);
      }
    }
  }

  private void consumeArticles(Map<String, Integer> requiredArticles) {

    for (Map.Entry<String, Integer> entry : requiredArticles.entrySet()) {

      String articleId = entry.getKey();
      int amount = entry.getValue();

      log.debug("Consuming article {} amount {}", articleId, amount);

      if (!articleService.consumeArticle(articleId, amount)) {
        throw new InsufficientStockException("Failed to consume article " + articleId);
      }
    }
  }
}
