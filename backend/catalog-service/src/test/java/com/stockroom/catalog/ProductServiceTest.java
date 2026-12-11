package com.stockroom.catalog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
 @Mock ProductRepository repo;
 ProductService service;
 @BeforeEach void setUp(){service=new ProductService(repo);}
 @Test void createsProductWithUniqueSku(){
  ProductRequest request=new ProductRequest("TEA-9","Green Tea","Grocery","Tea box",new BigDecimal("5.50"),8);
  when(repo.findBySkuIgnoreCase("TEA-9")).thenReturn(Optional.empty());
  when(repo.save(any(Product.class))).thenAnswer(call->{Product p=call.getArgument(0);p.id=42L;return p;});
  ProductView result=service.create(request);
  assertEquals(42L,result.id());assertEquals("TEA-9",result.sku());verify(repo).save(any(Product.class));
 }
 @Test void rejectsDuplicateSku(){
  when(repo.findBySkuIgnoreCase("TEA-9")).thenReturn(Optional.of(new Product("TEA-9","Other","Grocery","",BigDecimal.ONE,1)));
  assertThrows(IllegalArgumentException.class,()->service.create(new ProductRequest("TEA-9","Green Tea","Grocery","",BigDecimal.ONE,1)));
  verify(repo,never()).save(any(Product.class));
 }
}
