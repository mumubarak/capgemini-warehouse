package com.capgemini.warehouse.api;

import com.capgemini.warehouse.dto.ProductAvailabilityDTO;
import com.capgemini.warehouse.dto.request.SellRequestDTO;
import com.capgemini.warehouse.dto.response.SellResponseDTO;
import com.capgemini.warehouse.service.ProductService;
import com.capgemini.warehouse.service.SalesService;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/products")
public class ProductController {
  private static final Logger log = LoggerFactory.getLogger(ProductController.class);
  private final ProductService productService;
  private final SalesService salesService;

  public ProductController(ProductService productService, SalesService salesService) {
    this.productService = productService;
    this.salesService = salesService;
  }

  @GetMapping
  public List<ProductAvailabilityDTO> listAvailability() {
    log.info("Listing product availability");
    return productService.listProductAvailability().stream().toList();
  }

  @PostMapping("/sell")
  public ResponseEntity<SellResponseDTO> sell(@Valid @RequestBody SellRequestDTO req) {
    log.info("Selling product: {} quantity: {}", req.productId(), req.quantity());
    salesService.sellProduct(req.productId(), req.quantity());
    return ResponseEntity.ok(new SellResponseDTO("success", "product sold"));
  }
}
