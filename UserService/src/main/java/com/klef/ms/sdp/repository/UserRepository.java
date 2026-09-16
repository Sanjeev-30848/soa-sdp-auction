package com.klef.ms.sdp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klef.ms.sdp.entity.User;

public interface UserRepository extends JpaRepository<User, Long> 
{

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByContact(String contact);
}