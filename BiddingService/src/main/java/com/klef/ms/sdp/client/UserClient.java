package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import com.klef.ms.sdp.configuration.FeignConfig;
import com.klef.ms.sdp.dto.UserResponse;

@FeignClient(name = "UserService" 
,configuration = FeignConfig.class)
public interface UserClient {

	@GetMapping("/user/display/{id}")
	UserResponse getUserById(@PathVariable("id") Long id);

	@GetMapping("/user/me")
	UserResponse getCurrentUser();
	
	@GetMapping("/user/getbalance/{id}")
	Long getBalance(@PathVariable("id") Long id);
	
	  @PutMapping("/user/deduct/{id}/{amount}")
	  Long deductAmount(
			    @PathVariable("id") Long id,
			    @PathVariable("amount") Long amount
			);
	
}
