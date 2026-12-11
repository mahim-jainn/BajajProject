package com.stockroom.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import java.time.Instant;
import java.util.*;

@SpringBootApplication public class InventoryApplication {
 public static void main(String[] args){SpringApplication.run(InventoryApplication.class,args);}
 @Bean RestTemplate restTemplate(){return new RestTemplate();}
}
@Entity @Table(name="stock_balances",uniqueConstraints=@UniqueConstraint(columnNames="product_id")) class StockBalance {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(name="product_id",nullable=false,unique=true) Long productId;
 @Column(nullable=false) int quantityOnHand;
 Instant updatedAt=Instant.now();
 protected StockBalance(){} StockBalance(Long productId){this.productId=productId;}
}
@Entity @Table(name="stock_movements") class StockMovement {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false) Long productId;
 @Column(name="movement_type",nullable=false,length=12) String type;
 @Column(nullable=false) int quantity;
 @Column(length=100) String reference;
 @Column(length=300) String note;
 @Column(nullable=false) Instant createdAt=Instant.now();
 protected StockMovement(){} StockMovement(Long p,String t,int q,String r,String n){productId=p;type=t;quantity=q;reference=r;note=n;}
}
interface BalanceRepository extends JpaRepository<StockBalance,Long>{Optional<StockBalance> findByProductId(Long productId);List<StockBalance> findAllByOrderByProductId();}
interface MovementRepository extends JpaRepository<StockMovement,Long>{List<StockMovement> findByProductIdOrderByCreatedAtDesc(Long productId);}
record MovementRequest(@NotBlank @Pattern(regexp="RECEIPT|ISSUE") String type,@Positive int quantity,@Size(max=100) String reference,@Size(max=300) String note){}
record BalanceView(Long productId,int quantityOnHand,int reorderLevel,boolean lowStock,Instant updatedAt){}
record MovementView(Long id,Long productId,String type,int quantity,String reference,String note,Instant createdAt){static MovementView of(StockMovement m){return new MovementView(m.id,m.productId,m.type,m.quantity,m.reference,m.note,m.createdAt);}}
record RemoteProduct(Long id,String sku,String name,String category,String description,java.math.BigDecimal unitPrice,int reorderLevel,boolean active,Instant createdAt){}
@Service class InventoryService {
 final BalanceRepository balances;final MovementRepository movements;final RestTemplate http;final String catalog;
 InventoryService(BalanceRepository b,MovementRepository m,RestTemplate h,@Value("${catalog.url}") String c){balances=b;movements=m;http=h;catalog=c;}
 RemoteProduct product(Long id){try{return http.getForObject(catalog+"/api/products/"+id,RemoteProduct.class);}catch(org.springframework.web.client.HttpClientErrorException.NotFound e){throw new NoSuchElementException("Product not found: "+id);}catch(org.springframework.web.client.RestClientException e){throw new IllegalStateException("Catalog service is unavailable");}}
 List<BalanceView> list(){return balances.findAllByOrderByProductId().stream().map(b->{int level=product(b.productId).reorderLevel();return view(b,level);}).toList();}
 BalanceView get(Long id){int level=product(id).reorderLevel();StockBalance b=balances.findByProductId(id).orElseGet(()->new StockBalance(id));return view(b,level);}
 private BalanceView view(StockBalance b,int level){return new BalanceView(b.productId,b.quantityOnHand,level,b.quantityOnHand<=level,b.updatedAt);}
 List<MovementView> history(Long id){product(id);return movements.findByProductIdOrderByCreatedAtDesc(id).stream().map(MovementView::of).toList();}
 @Transactional synchronized MovementView move(Long id,MovementRequest r){product(id);StockBalance b=balances.findByProductId(id).orElseGet(()->new StockBalance(id));if(r.type().equals("ISSUE")&&r.quantity()>b.quantityOnHand)throw new IllegalArgumentException("Insufficient stock for this issue");b.quantityOnHand+=r.type().equals("RECEIPT")?r.quantity():-r.quantity();b.updatedAt=Instant.now();balances.save(b);return MovementView.of(movements.save(new StockMovement(id,r.type(),r.quantity(),r.reference(),r.note())));}
}
@RestController @RequestMapping("/api/inventory") @CrossOrigin(origins="${APP_ORIGIN:http://localhost:4200}") class InventoryController {
 final InventoryService service;InventoryController(InventoryService s){service=s;}
 @GetMapping List<BalanceView> list(){return service.list();}
 @GetMapping("/{productId}") BalanceView get(@PathVariable Long productId){return service.get(productId);}
 @GetMapping("/{productId}/movements") List<MovementView> history(@PathVariable Long productId){return service.history(productId);}
 @PostMapping("/{productId}/movements") ResponseEntity<MovementView> move(@PathVariable Long productId,@Valid @RequestBody MovementRequest r){return ResponseEntity.status(201).body(service.move(productId,r));}
 @ExceptionHandler(NoSuchElementException.class) ResponseEntity<Map<String,String>> missing(Exception e){return ResponseEntity.status(404).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<Map<String,String>> invalid(Exception e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(IllegalStateException.class) ResponseEntity<Map<String,String>> unavailable(Exception e){return ResponseEntity.status(503).body(Map.of("error",e.getMessage()));}
}
