package com.klef.ms.sdp.repository;

import java.util.Optional;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.entity.UserRole;

import jakarta.transaction.Transactional;

import java.util.List;


public interface UserRepository extends JpaRepository<User, Long> 
{

//    Optional<User>  findByEmailAndPassword(String email, String password);
    
    Optional<User>  findByEmail(String email);
    
    List<User> findByRole(UserRole role);

    boolean existsByEmail(String email);

    boolean existsByContact(String contact);
    
//    @Modifying
//    @Transactional
    @Query("""
        UPDATE User u
        SET u.balance = u.balance - :amount
        WHERE u.id = :id AND u.balance >= :amount
        """)
    int deductBalance(@Param("id") Long id, @Param("amount") Long amount);

//    @Modifying
//    @Transactional
    @Query("UPDATE User u SET u.balance = :amount WHERE u.id = :id")
    int setBalance(@Param("amount") Long amount, @Param("id") Long id);
    
}