package com.capgemini.warehouse.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entity
@Table(name = "product")
public class Product {
  private static final Logger log = LoggerFactory.getLogger(Product.class);

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  private double price;

  @JsonProperty("contain_articles")
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "product_id")
  private List<ProductArticle> components;

  public Product() {}

  public Product(String name, double price, List<ProductArticle> components) {
    this.name = name;
    this.price = price;
    this.components = components;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public double getPrice() {
    return price;
  }

  public void setPrice(double price) {
    this.price = price;
  }

  public List<ProductArticle> getComponents() {
    return components;
  }

  public void setComponents(List<ProductArticle> components) {
    this.components = components;
  }
}
