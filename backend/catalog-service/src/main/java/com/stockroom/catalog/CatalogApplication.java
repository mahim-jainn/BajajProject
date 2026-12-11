package com.stockroom.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@SpringBootApplication
public class CatalogApplication {
 public static void main(String[] args){SpringApplication.run(CatalogApplication.class,args);}
 @Bean CommandLineRunner seed(ProductRepository repo){return args->{if(repo.count()==0){repo.save(new Product("TEA-001","Breakfast Tea","Grocery","Fictional 100-bag carton",new BigDecimal("4.50"),10));repo.save(new Product("MUG-002","Ceramic Mug","Housewares","Blue 350 ml mug",new BigDecimal("7.25"),8));repo.save(new Product("PEN-003","Ballpoint Pen","Stationery","Black ink, pack of 10",new BigDecimal("3.10"),15));}};}
}

@Entity @Table(name="products", uniqueConstraints=@UniqueConstraint(columnNames="sku"))
class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false,unique=true,length=50) String sku;
 @Column(nullable=false,length=120) String name;
 @Column(nullable=false,length=80) String category;
 @Column(length=500) String description;
 @Column(nullable=false,precision=12,scale=2) BigDecimal unitPrice;
 @Column(nullable=false) int reorderLevel;
 @Column(nullable=false) boolean active=true;
 Instant createdAt=Instant.now();
 protected Product(){}
 Product(String sku,String name,String category,String description,BigDecimal price,int reorder){this.sku=sku;this.name=name;this.category=category;this.description=description;this.unitPrice=price;this.reorderLevel=reorder;}
}
interface ProductRepository extends JpaRepository<Product,Long>{List<Product> findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndSkuContainingIgnoreCase(String name,String sku); List<Product> findByActiveTrueAndCategoryIgnoreCase(String category); List<Product> findByActiveTrue(); Optional<Product> findBySkuIgnoreCase(String sku);}
record ProductRequest(@NotBlank @Size(max=50) String sku,@NotBlank @Size(max=120) String name,@NotBlank @Size(max=80) String category,@Size(max=500) String description,@NotNull @DecimalMin("0.00") BigDecimal unitPrice,@Min(0) int reorderLevel){}
record ProductView(Long id,String sku,String name,String category,String description,BigDecimal unitPrice,int reorderLevel,boolean active,Instant createdAt){static ProductView of(Product p){return new ProductView(p.id,p.sku,p.name,p.category,p.description,p.unitPrice,p.reorderLevel,p.active,p.createdAt);}}

@Service class ProductService {
 final ProductRepository repo; ProductService(ProductRepository repo){this.repo=repo;}
 List<ProductView> list(String search,String category){List<Product> all;if(category!=null&&!category.isBlank())all=repo.findByActiveTrueAndCategoryIgnoreCase(category);else if(search!=null&&!search.isBlank())all=repo.findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndSkuContainingIgnoreCase(search,search);else all=repo.findByActiveTrue();return all.stream().filter(p->category==null||category.isBlank()||p.category.equalsIgnoreCase(category)).map(ProductView::of).toList();}
 Product get(Long id){return repo.findById(id).filter(p->p.active).orElseThrow(()->new NoSuchElementException("Product not found: "+id));}
 ProductView create(ProductRequest r){if(repo.findBySkuIgnoreCase(r.sku()).isPresent())throw new IllegalArgumentException("SKU already exists");Product p=new Product(r.sku().trim(),r.name().trim(),r.category().trim(),r.description(),r.unitPrice(),r.reorderLevel());return ProductView.of(repo.save(p));}
 ProductView update(Long id,ProductRequest r){Product p=get(id);repo.findBySkuIgnoreCase(r.sku()).filter(other->!other.id.equals(id)).ifPresent(other->{throw new IllegalArgumentException("SKU already exists");});p.sku=r.sku().trim();p.name=r.name().trim();p.category=r.category().trim();p.description=r.description();p.unitPrice=r.unitPrice();p.reorderLevel=r.reorderLevel();return ProductView.of(repo.save(p));}
 void deactivate(Long id){Product p=get(id);p.active=false;repo.save(p);}
}
@RestController @RequestMapping("/api/products") @CrossOrigin(origins="${APP_ORIGIN:http://localhost:4200}") class ProductController {
 final ProductService service; ProductController(ProductService s){service=s;}
 @GetMapping List<ProductView> list(@RequestParam(required=false) String search,@RequestParam(required=false) String category){return service.list(search,category);}
 @GetMapping("/{id}") ProductView get(@PathVariable Long id){return ProductView.of(service.get(id));}
 @PostMapping ResponseEntity<ProductView> create(@Valid @RequestBody ProductRequest r){return ResponseEntity.status(201).body(service.create(r));}
 @PutMapping("/{id}") ProductView update(@PathVariable Long id,@Valid @RequestBody ProductRequest r){return service.update(id,r);}
 @DeleteMapping("/{id}") ResponseEntity<Void> delete(@PathVariable Long id){service.deactivate(id);return ResponseEntity.noContent().build();}
 @ExceptionHandler(NoSuchElementException.class) ResponseEntity<Map<String,String>> missing(Exception e){return ResponseEntity.status(404).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<Map<String,String>> duplicate(Exception e){return ResponseEntity.status(409).body(Map.of("error",e.getMessage()));}
}
