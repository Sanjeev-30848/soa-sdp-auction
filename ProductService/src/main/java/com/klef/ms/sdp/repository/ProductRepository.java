package com.klef.ms.sdp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>
{
	List<Product> findByRidOrderByIdAsc(Long rid);
	
	Long countByrid(Long rid);
	
}
