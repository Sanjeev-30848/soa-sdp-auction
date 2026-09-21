package com.klef.ms.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.AuctionClient;
import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.repository.UserRepository;
import com.klef.ms.sdp.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService
{
    @Autowired
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;
    
    private final AuctionClient auctionclient;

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
                .password(passwordEncoder.encode(request.getPassword()))
                .contact(request.getContact())
                .role(request.getRole())
                .build();

        User savedUser = repository.save(user);

        return mapToResponse(savedUser);
    }

    @Override
    public List<UserResponse> getAllUsers() 
    {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) 
    {
        User user = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found with id : " + id));
        return mapToResponse(user);
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest request) 
    {
        User user = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found with id : " + id));

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        if (request.getPassword() != null &&!request.getPassword().isBlank())
        {
            user.setPassword( passwordEncoder.encode(request.getPassword()));
        }

        user.setContact(request.getContact());
        user.setRole(request.getRole());

        User updatedUser = repository.save(user);

        return mapToResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) 
    {
        User user = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found with id : " + id));

        repository.delete(user);
    }

    @Override
    public UserResponse userLogin(LoginRequest request) 
    {
        User user = repository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(),user.getPassword())) 
        {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user);

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .contact(user.getContact())
                .role(user.getRole())
                .token(token)
                .build();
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

	@Override
	public String createRoom(CreateRoomRequest cr) 
	{
		return auctionclient.createRoom(cr);
	}
}