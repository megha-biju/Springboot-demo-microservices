package com.demo.microservices.product.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.demo.microservices.product.model.Product;

public interface ProductRepository extends MongoRepository<Product, String> {

}
