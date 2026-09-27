package com.klef.ms.sdp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klef.ms.sdp.entity.User;
import java.util.List;


public interface UserRepository extends JpaRepository<User, Long> 
{

//    Optional<User>  findByEmailAndPassword(String email, String password);
    
    Optional<User>  findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByContact(String contact);
}