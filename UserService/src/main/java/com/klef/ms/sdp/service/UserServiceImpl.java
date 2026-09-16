package com.klef.ms.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService 
{

    @Autowired
    private UserRepository repository;

    // Add User
    @Override
    public UserResponse saveUser(UserRequest request) 
    {

        if (repository.existsByEmail(request.getEmail())) 
        {
            throw new RuntimeException("Email already exists");
        }

        if (repository.existsByContact(request.getContact())) 
        {
            throw new RuntimeException("Contact already exists");
        }


        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .contact(request.getContact())
                .role(request.getRole())
                .build();


        User savedUser = repository.save(user);

        return mapToResponse(savedUser);
    }


   // Display all users
    @Override
    public List<UserResponse> getAllUsers() 
    {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Get user by id
    @Override
    public UserResponse getUserById(Long id) 
    {

        User user = repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException(
                        "User not found with id : " + id
                    )
                );


        return mapToResponse(user);
    }

    // update user
    @Override
    public UserResponse updateUser(
            Long id,
            UserRequest request) 
    {

        User user = repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException(
                        "User not found with id : " + id
                    )
                );


        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setContact(request.getContact());
        user.setRole(request.getRole());


        User updatedUser = repository.save(user);

        return mapToResponse(updatedUser);
    }


   // Delete user
    @Override
    public void deleteUser(Long id) 
    {

        User user = repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException(
                        "User not found with id : " + id
                    )
                );


        repository.delete(user);
    }

    private UserResponse mapToResponse(User user) 
    {

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .contact(user.getContact())
                .role(user.getRole())
                .build();
    }
}