package com.capgemini.warehouse.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entity
@Table(name = "article", uniqueConstraints = @UniqueConstraint(columnNames = "art_id"))
public class Article {
  private static final Logger log = LoggerFactory.getLogger(Article.class);

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @JsonProperty("art_id")
  @Column(name = "art_id", nullable = false, unique = true)
  private String artId;

  private String name;

  private int stock;

  public Article() {}

  public Article(String artId, String name, int stock) {
    this.artId = artId;
    this.name = name;
    this.stock = stock;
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

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public int getStock() {
    return stock;
  }

  public void setStock(int stock) {
    this.stock = stock;
  }
}
