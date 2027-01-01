package com.nexusgate.product.controller;
import com.nexusgate.product.dto.ProductRequest;
import com.nexusgate.product.dto.ProductResponse;
import com.nexusgate.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
@RestController @RequestMapping("/products")
public class ProductController {
 private final ProductService service;
 public ProductController(ProductService service){this.service=service;}
 @GetMapping public Page<ProductResponse> list(@RequestParam(required=false) String q,@RequestParam(required=false) String category,
  @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
  if(page<0||size<1||size>100)throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
  return service.list(q,category,PageRequest.of(page,size,Sort.by("id").ascending())).map(ProductResponse::from);
 }
 @GetMapping("/{id}") public ProductResponse get(@PathVariable long id){return ProductResponse.from(service.get(id));}
 @PostMapping public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request){
  var created=service.create(request); URI location=ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.getId()).toUri();
  return ResponseEntity.created(location).body(ProductResponse.from(created));
 }
 @PutMapping("/{id}") public ProductResponse update(@PathVariable long id,@Valid @RequestBody ProductRequest request){return ProductResponse.from(service.update(id,request));}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id){service.delete(id);return ResponseEntity.noContent().build();}
}
