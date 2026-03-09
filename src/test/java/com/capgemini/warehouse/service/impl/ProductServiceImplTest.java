package com.capgemini.warehouse.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.capgemini.warehouse.model.Product;
import com.capgemini.warehouse.model.ProductArticle;
import com.capgemini.warehouse.repository.ProductRepository;
import com.capgemini.warehouse.service.ArticleService;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class ProductServiceImplTest {
  @Mock private ProductRepository productRepository;
  @Mock private ArticleService articleService;
  @InjectMocks private ProductServiceImpl productService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void testGetProductById() {
    Product p = new Product();
    when(productRepository.findById(1L)).thenReturn(Optional.of(p));
    Optional<Product> result = productService.getProductById(1L);
    assertTrue(result.isPresent());
    assertEquals(p, result.get());
  }

  @Test
  void testCalculateAvailability_NormalCase() {
    ProductArticle a1 = mock(ProductArticle.class);
    when(a1.getArtId()).thenReturn("A1");
    when(a1.getAmount()).thenReturn(2);
    ProductArticle a2 = mock(ProductArticle.class);
    when(a2.getArtId()).thenReturn("A2");
    when(a2.getAmount()).thenReturn(1);
    Product p = mock(Product.class);
    when(p.getComponents()).thenReturn(Arrays.asList(a1, a2));
    when(articleService.getStock("A1")).thenReturn(Optional.of(10));
    when(articleService.getStock("A2")).thenReturn(Optional.of(3));
    int avail = productService.calculateAvailability(p);
    // A1: 10/2=5, A2: 3/1=3, min=3
    assertEquals(3, avail);
  }

  @Test
  void testCalculateAvailability_NullProduct() {
    assertEquals(0, productService.calculateAvailability(null));
  }

  @Test
  void testCalculateAvailability_NullComponents() {
    Product p = mock(Product.class);
    when(p.getComponents()).thenReturn(null);
    assertEquals(0, productService.calculateAvailability(p));
  }

  @Test
  void testCalculateAvailability_ZeroOrNegativeAmount() {
    ProductArticle a1 = mock(ProductArticle.class);
    when(a1.getArtId()).thenReturn("A1");
    when(a1.getAmount()).thenReturn(0);
    ProductArticle a2 = mock(ProductArticle.class);
    when(a2.getArtId()).thenReturn("A2");
    when(a2.getAmount()).thenReturn(-1);
    Product p = mock(Product.class);
    when(p.getComponents()).thenReturn(Arrays.asList(a1, a2));
    int avail = productService.calculateAvailability(p);
    assertEquals(0, avail);
  }

  @Test
  void testCalculateAvailability_ZeroStock() {
    ProductArticle a1 = mock(ProductArticle.class);
    when(a1.getArtId()).thenReturn("A1");
    when(a1.getAmount()).thenReturn(2);
    Product p = mock(Product.class);
    when(p.getComponents()).thenReturn(List.of(a1));
    when(articleService.getStock("A1")).thenReturn(Optional.of(0));
    int avail = productService.calculateAvailability(p);
    assertEquals(0, avail);
  }
}
