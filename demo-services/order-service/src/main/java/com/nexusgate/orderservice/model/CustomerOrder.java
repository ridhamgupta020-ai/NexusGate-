package com.nexusgate.orderservice.model;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;
@Entity @Table(name="orders") public class CustomerOrder{
 public enum Status{PLACED,CONFIRMED,SHIPPED,DELIVERED,CANCELLED}
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;@Column(name="customer_id",nullable=false) private Long customerId;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private Status status;@Column(nullable=false,precision=12,scale=2) private BigDecimal total;
 @Column(nullable=false,length=1000) private String note;@Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;@Column(name="updated_at",nullable=false) private Instant updatedAt;
 protected CustomerOrder(){}public CustomerOrder(Long customerId,BigDecimal total,String note){this.customerId=customerId;this.total=total;this.note=note;this.status=Status.PLACED;}
 @PrePersist void insert(){Instant n=Instant.now();createdAt=n;updatedAt=n;}@PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
 public Long getId(){return id;}public Long getCustomerId(){return customerId;}public Status getStatus(){return status;}public BigDecimal getTotal(){return total;}public String getNote(){return note;}public Instant getCreatedAt(){return createdAt;}public Instant getUpdatedAt(){return updatedAt;}
 public void setStatus(Status s){status=s;}public void setNote(String n){note=n;}}
