package com.nexusgate.product.service;
import com.nexusgate.product.dto.ProductRequest;
import com.nexusgate.product.model.Product;
import com.nexusgate.product.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ProductService {
 private final ProductRepository repository;
 public ProductService(ProductRepository repository){this.repository=repository;}
 @Transactional(readOnly=true) public Page<Product> list(String q,String category,Pageable pageable){
  boolean hasQ=q!=null&&!q.isBlank(), hasC=category!=null&&!category.isBlank();
  if(hasQ&&hasC)return repository.findByNameContainingIgnoreCaseAndCategoryIgnoreCase(q.trim(),category.trim(),pageable);
  if(hasQ)return repository.findByNameContainingIgnoreCase(q.trim(),pageable);
  if(hasC)return repository.findByCategoryIgnoreCase(category.trim(),pageable);
  return repository.findAll(pageable);
 }
 @Transactional(readOnly=true) public Product get(long id){return repository.findById(id).orElseThrow(()->new EntityNotFoundException("Product not found"));}
 @Transactional public Product create(ProductRequest r){return repository.save(new Product(r.name(),r.description(),r.category(),r.price()));}
 @Transactional public Product update(long id,ProductRequest r){Product p=get(id);p.update(r.name(),r.description(),r.category(),r.price());return p;}
 @Transactional public void delete(long id){if(!repository.existsById(id))throw new EntityNotFoundException("Product not found");repository.deleteById(id);}
}
