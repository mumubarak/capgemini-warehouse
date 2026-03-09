package com.capgemini.warehouse.service.impl;

import com.capgemini.warehouse.dto.ProductAvailabilityDTO;
import com.capgemini.warehouse.model.Product;
import com.capgemini.warehouse.repository.ProductRepository;
import com.capgemini.warehouse.service.ArticleService;
import com.capgemini.warehouse.service.ProductService;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {
  private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
  private final ProductRepository productRepository;
  private final ArticleService inventoryStore;

  public ProductServiceImpl(ProductRepository productRepository, ArticleService inventoryStore) {
    this.productRepository = productRepository;
    this.inventoryStore = inventoryStore;
  }

  @Override
  public Collection<ProductAvailabilityDTO> listProductAvailability() {
    String correlationId = UUID.randomUUID().toString();
    MDC.put("correlationId", correlationId);
    try {
      log.info("Listing product availability");
      Collection<ProductAvailabilityDTO> result =
          productRepository.findAll().stream()
              .map(p -> new ProductAvailabilityDTO(p.getName(), calculateAvailability(p)))
              .toList();
      log.info("Found {} products", result.size());
      return result;
    } finally {
      MDC.clear();
    }
  }

  @Override
  public Optional<Product> getProductById(Long id) {
    log.debug("Getting product by id: {}", id);
    return productRepository.findById(id);
  }

  @Override
  public int calculateAvailability(Product product) {

    if (product == null || product.getComponents() == null) {
      log.warn("Product or components are null for availability calculation");
      return 0;
    }

    int availability =
        product.getComponents().stream()
            .filter(component -> component.getAmount() > 0)
            .mapToInt(
                component -> {
                  int stock = inventoryStore.getStock(component.getArtId()).orElse(0);
                  return stock / component.getAmount();
                })
            .min()
            .orElse(0);

    log.debug("Calculated availability for product {}: {}", product.getName(), availability);
    return availability;
  }
}
