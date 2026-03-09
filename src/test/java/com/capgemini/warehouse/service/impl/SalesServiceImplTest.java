package com.capgemini.warehouse.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.capgemini.warehouse.exception.InsufficientStockException;
import com.capgemini.warehouse.exception.ResourceNotFoundException;
import com.capgemini.warehouse.model.Product;
import com.capgemini.warehouse.model.ProductArticle;
import com.capgemini.warehouse.service.ArticleService;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

class SalesServiceImplTest {

  @Mock private ProductServiceImpl productService;

  @Mock private ArticleService articleService;

  @InjectMocks private SalesServiceImpl salesService;

  private Product product;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);

    ProductArticle article = mock(ProductArticle.class);
    when(article.getArtId()).thenReturn("A1");
    when(article.getAmount()).thenReturn(1);

    product = mock(Product.class);
    when(product.getComponents()).thenReturn(List.of(article));
  }

  @Test
  void sellProduct_success() {

    when(productService.getProductById(1L)).thenReturn(Optional.of(product));
    when(productService.calculateAvailability(product)).thenReturn(5);
    when(articleService.getStock("A1")).thenReturn(Optional.of(10));
    when(articleService.consumeArticle("A1", 1)).thenReturn(true);

    salesService.sellProduct(1L, 1);

    verify(articleService).consumeArticle("A1", 1);
  }

  @Test
  void sellProduct_productNotFound() {

    when(productService.getProductById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> salesService.sellProduct(1L, 1));
  }

  @Test
  void sellProduct_insufficientProductStock() {

    when(productService.getProductById(1L)).thenReturn(Optional.of(product));
    when(productService.calculateAvailability(product)).thenReturn(0);

    assertThrows(InsufficientStockException.class, () -> salesService.sellProduct(1L, 1));
  }

  @Test
  void sellProduct_insufficientArticleStock() {

    when(productService.getProductById(1L)).thenReturn(Optional.of(product));
    when(productService.calculateAvailability(product)).thenReturn(5);
    when(articleService.getStock("A1")).thenReturn(Optional.of(0));

    assertThrows(InsufficientStockException.class, () -> salesService.sellProduct(1L, 1));
  }

  @Test
  void sellProduct_concurrentRequests_onlyLimitedSuccess() throws InterruptedException {

    when(productService.getProductById(1L)).thenReturn(Optional.of(product));
    when(productService.calculateAvailability(product)).thenReturn(2);

    AtomicInteger stock = new AtomicInteger(2);

    when(articleService.getStock("A1")).thenAnswer(i -> Optional.of(stock.get()));

    when(articleService.consumeArticle("A1", 1)).thenAnswer(i -> stock.getAndDecrement() > 0);

    ExecutorService executor = Executors.newFixedThreadPool(5);

    int success = 0;

    for (Future<?> f :
        executor.invokeAll(
            List.of(
                () -> {
                  salesService.sellProduct(1L, 1);
                  return null;
                },
                () -> {
                  salesService.sellProduct(1L, 1);
                  return null;
                },
                () -> {
                  salesService.sellProduct(1L, 1);
                  return null;
                },
                () -> {
                  salesService.sellProduct(1L, 1);
                  return null;
                },
                () -> {
                  salesService.sellProduct(1L, 1);
                  return null;
                }))) {
      try {
        f.get();
        success++;
      } catch (ExecutionException ignored) {
      }
    }

    executor.shutdown();

    assertEquals(2, success);
  }
}
