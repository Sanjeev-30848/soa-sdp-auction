package com.klef.ms.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.klef.ms.sdp.dto.ProductRequest;
import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.entity.Product;
import com.klef.ms.sdp.repository.ProductRepository;

@Service
public class ProductServiceImpl implements ProductService 
{

    @Autowired
    private ProductRepository repository;

    @Override
    public ProductResponse saveProduct(ProductRequest request) {

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .baseprice(request.getBaseprice())
                .imageUrl(request.getImageUrl())
                .build();

        Product savedProduct = repository.save(product);

        return mapToResponse(savedProduct);
    }

    @Override
    public List<ProductResponse> getAllProducts() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse getProductById(Long id) {

        Product product = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found with id : " + id
                        )
                );

        return mapToResponse(product);
    }

    @Override
    public ProductResponse updateProduct(
            Long id,
            ProductRequest request) {

        Product product = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found with id : " + id
                        )
                );

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setBaseprice(request.getBaseprice());

        Product updatedProduct = repository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {

        Product product = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found with id : " + id
                        )
                );

        repository.delete(product);
    }

    private ProductResponse mapToResponse(Product product) {

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .baseprice(product.getBaseprice())
                .build();
    }
}