package com.demo.microservices.order.dto;

import java.math.BigDecimal;

import org.springframework.boot.autoconfigure.security.SecurityProperties.User;

public record OrderRequest(Long id, String orderNumber, String skuCode, 
                          BigDecimal price, Integer quantity,UserDetails userDetails) {

     public record UserDetails(String email, String firstName, String lastName) {}                       

}
