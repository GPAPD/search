
package com.pravix.search.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private int stock;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal supplierPrice;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal sellingPrice;

    @Column(nullable = false)
    private boolean activeState = false;
}
