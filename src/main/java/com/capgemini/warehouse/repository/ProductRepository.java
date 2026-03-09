package com.capgemini.warehouse.repository;

import com.capgemini.warehouse.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
  // findById is inherited from JpaRepository
}
