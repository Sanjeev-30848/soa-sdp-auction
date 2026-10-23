package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.ProductRequest;
import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.service.ProductService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/product")
@CrossOrigin("*")
public class ProductController
{

    @Autowired
    private ProductService service;

    @GetMapping("/")
    public String home() 
    {
        return "Product Service Project";
    }

    // Add product
    @PostMapping("/add")
    public ResponseEntity<ProductResponse> saveProduct(@Valid @RequestBody ProductRequest request) {
        return new ResponseEntity<>(service.saveProduct(request), HttpStatus.CREATED);
    }

    // Display all products
    @GetMapping("/displayall")
    public ResponseEntity<List<ProductResponse>> getAllProducts() 
    {
        return ResponseEntity.ok(service.getAllProducts());
    }

    // Display product by id
    @GetMapping("/display/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) 
    {
        return ResponseEntity.ok(service.getProductById(id));
    }

    // Update product
    @PutMapping("/update/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) 
    {
        return ResponseEntity.ok(service.updateProduct(id, request));
    }

    @GetMapping("/room/{id}")
    public List<ProductResponse> findProductsOfRoom(@PathVariable Long id) {
        return service.findProductsOfRoom(id);
    }
    
    // Delete product
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) 
    {
        service.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully");
    }
 
//    @PutMapping("/")
//    public void updateState() {
//    	
//    }
//    
    
    
}