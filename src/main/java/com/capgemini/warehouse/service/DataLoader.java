package com.capgemini.warehouse.service;

import com.capgemini.warehouse.exception.DataLoadException;
import com.capgemini.warehouse.model.Article;
import com.capgemini.warehouse.model.Product;
import com.capgemini.warehouse.model.ProductArticle;
import com.capgemini.warehouse.repository.ArticleRepository;
import com.capgemini.warehouse.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DataLoader {
  private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
  private final ObjectMapper mapper;
  private final ArticleRepository articleRepository;
  private final ProductRepository productRepository;
  private final EntityManager entityManager;

  public DataLoader(
      ObjectMapper mapper,
      ArticleRepository articleRepository,
      ProductRepository productRepository,
      EntityManager entityManager) {
    this.mapper = mapper;
    this.articleRepository = articleRepository;
    this.productRepository = productRepository;
    this.entityManager = entityManager;
  }

  /** Load inventory data */
  @Transactional
  public void loadInventory(File file) {

    InventoryWrapper wrapper = readJson(file, InventoryWrapper.class);

    Map<String, Article> existing =
        articleRepository.findAll().stream()
            .collect(Collectors.toMap(Article::getArtId, Function.identity()));

    List<Article> toSave = new ArrayList<>();

    for (Article article : wrapper.inventory()) {

      validateArticle(article);

      Article entity = existing.get(article.getArtId());

      if (entity == null) {
        toSave.add(article);
        log.info("Insert article {}", article.getArtId());
      } else {
        entity.setName(article.getName());
        entity.setStock(article.getStock());
        toSave.add(entity);
        log.info("Update article {}", article.getArtId());
      }
    }

    articleRepository.saveAll(toSave);
    entityManager.flush();
  }

  /** Load product data */
  @Transactional
  public void loadProducts(File file) {

    ProductWrapper wrapper = readJson(file, ProductWrapper.class);

    Map<String, Article> articles =
        articleRepository.findAll().stream()
            .collect(Collectors.toMap(Article::getArtId, Function.identity()));

    Map<String, Product> existingProducts =
        productRepository.findAll().stream()
            .collect(Collectors.toMap(Product::getName, Function.identity()));

    List<Product> toSave = new ArrayList<>();

    for (Product product : wrapper.products()) {

      validateProduct(product, articles);

      Product entity = existingProducts.get(product.getName());

      if (entity == null) {
        toSave.add(product);
        log.info("Insert product {}", product.getName());
      } else {
        entity.setPrice(product.getPrice());
        entity.setComponents(product.getComponents());
        toSave.add(entity);
        log.info("Update product {}", product.getName());
      }
    }

    productRepository.saveAll(toSave);
    entityManager.flush();
  }

  /** Clear all products and articles from the database */
  @Transactional
  public void clearDatabase() {
    productRepository.deleteAll();
    articleRepository.deleteAll();
    log.info("Database cleared: all products and articles deleted");
  }

  /** Generic JSON reader */
  private <T> T readJson(File file, Class<T> clazz) {
    if (file == null || !file.exists()) {

      throw new DataLoadException("File not found: " + file);
    }

    try {
      return mapper.readValue(file, clazz);
    } catch (IOException e) {
      throw new DataLoadException("Failed to read JSON " + file, e);
    }
  }

  private void validateArticle(Article article) {
    if (article.getArtId() == null || article.getArtId().isBlank()) {
      throw new DataLoadException("Article missing art_id");
    }
  }

  private void validateProduct(Product product, Map<String, Article> articles) {

    if (product.getName() == null || product.getName().isBlank()) {
      throw new DataLoadException("Product missing name");
    }

    if (product.getComponents() == null) return;

    for (ProductArticle comp : product.getComponents()) {

      if (comp.getArtId() == null || comp.getArtId().isBlank()) {
        throw new DataLoadException("Product " + product.getName() + " has invalid component");
      }

      if (!articles.containsKey(comp.getArtId())) {
        throw new DataLoadException(
            "Product " + product.getName() + " references unknown article " + comp.getArtId());
      }
    }
  }

  /** JSON wrappers */
  record InventoryWrapper(List<Article> inventory) {}

  record ProductWrapper(List<Product> products) {}
}
