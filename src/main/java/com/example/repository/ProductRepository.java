package com.example.repository;

import java.util.List;
import java.util.Optional;

import com.example.model.Product;

public interface ProductRepository {

    List<Product> findAll();

    Optional<Product> findById(long id);

    void save(Product product);

    void deleteById(long id);
}
