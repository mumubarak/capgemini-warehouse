package com.capgemini.warehouse.service;

import com.capgemini.warehouse.dto.ProductAvailabilityDTO;
import com.capgemini.warehouse.model.Product;
import java.util.Collection;
import java.util.Optional;

public interface ProductService {
  Collection<ProductAvailabilityDTO> listProductAvailability();

  Optional<Product> getProductById(Long id);

  int calculateAvailability(Product p);
}
