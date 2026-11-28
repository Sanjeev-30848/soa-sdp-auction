package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.dto.ProductDetailsResponse;

@FeignClient(name = "ProductService")
public interface ProductClient {
    @GetMapping("/product/display/{id}")
    ProductDetailsResponse getProduct(@PathVariable("id") Long id);
}
