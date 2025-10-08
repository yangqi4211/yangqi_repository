package org.yq.lock.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Product {

    private Long id;
    private String productName;
    private String version;
    private Integer stockQuantity;
    private BigDecimal price;
    private BigDecimal costPrice;
}
