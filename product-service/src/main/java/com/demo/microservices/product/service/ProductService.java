package com.demo.microservices.product.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.demo.microservices.product.dto.ProductRequest;
import com.demo.microservices.product.dto.ProductResponse;
import com.demo.microservices.product.model.Product;
import com.demo.microservices.product.repository.ProductRepository;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
    private final ProductRepository productRepository;


    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = Product.builder()
                .name(productRequest.name())
                .description(productRequest.description())
                .price(productRequest.price())
                .build();
        productRepository.save(product);
        log.info("Productis saved");
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice());
    }


    public List<ProductResponse> getAllProducts() {
      return productRepository.findAll()
        .stream()
        .map(product->new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice()
        )).toList();
    }
}
