package com.capgemini.warehouse.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entity
@Table(name = "product_article")
public class ProductArticle {
  private static final Logger log = LoggerFactory.getLogger(ProductArticle.class);

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @JsonProperty("art_id")
  @Column(name = "art_id")
  private String artId;

  @JsonProperty("amount_of")
  @Column(name = "quantity")
  private int amount;

  public ProductArticle() {}

  public ProductArticle(String artId, int amount) {
    this.artId = artId;
    this.amount = amount;
  }

  public Long getId() {
    return id;
  }

  public String getArtId() {
    return artId;
  }

  public void setArtId(String artId) {
    this.artId = artId;
  }

  public int getAmount() {
    return amount;
  }

  public void setAmount(int amount) {
    this.amount = amount;
  }
}
