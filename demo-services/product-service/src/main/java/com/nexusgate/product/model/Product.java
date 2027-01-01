package com.nexusgate.product.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity @Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 160) private String name;
    @Column(nullable = false, length = 2000) private String description;
    @Column(nullable = false, length = 80) private String category;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal price;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    protected Product() {}
    public Product(String name, String description, String category, BigDecimal price) {
        this.name=name; this.description=description; this.category=category; this.price=price;
    }
    @PrePersist void beforeInsert() { Instant now=Instant.now(); createdAt=now; updatedAt=now; }
    @PreUpdate void beforeUpdate() { updatedAt=Instant.now(); }
    public Long getId(){return id;} public String getName(){return name;} public String getDescription(){return description;}
    public String getCategory(){return category;} public BigDecimal getPrice(){return price;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
    public void update(String n,String d,String c,BigDecimal p){name=n;description=d;category=c;price=p;}
}
