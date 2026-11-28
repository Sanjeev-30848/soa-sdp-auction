package com.klef.ms.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.AuctionClient;
import com.klef.ms.sdp.dto.ProductRequest;
import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.entity.Product;
import com.klef.ms.sdp.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService 
{

    @Autowired
    private ProductRepository repository;
    
    private final AuctionClient auctionclient ;

    @Override
    public ProductResponse saveProduct(ProductRequest request) {

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .rid(request.getRid())
                .baseprice(request.getBaseprice())
                .imageUrl(request.getImageUrl())
                .build();

        Long existingCount = getCount(request.getRid());

        System.out.println("Room ID: " + request.getRid());
        System.out.println("Existing count: " + existingCount);
        
        Product savedProduct = repository.save(product);

        if(existingCount == 0) {
        	auctionclient.openRoom(request.getRid());
        	System.out.println("set to open");
        }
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
                .imageUrl(product.getImageUrl())
                .rid(product.getRid())
                .build();
    }

    @Override
    public List<ProductResponse> findProductsOfRoom(Long id) {
        List<Product> list = repository.findByRidOrderByIdAsc(id);

        return list.stream()
                .map(product -> ProductResponse.builder()
                        .id(product.getId())
                        .name(product.getName())
                        .description(product.getDescription())
                        .baseprice(product.getBaseprice())
                        .imageUrl(product.getImageUrl())
                        .rid(product.getRid())
                        .build())
                .toList();
    }

	@Override
	public Long getCount(Long rid) {
		return repository.countByrid(rid) ;
	}
}
