package com.capgemini.warehouse.service;

import java.util.Optional;

public interface ArticleService {
  Optional<Integer> getStock(String artId);

  boolean consumeArticle(String artId, int amount);
}
