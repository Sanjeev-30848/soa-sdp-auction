package com.klef.ms.sdp.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.management.RuntimeErrorException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.AuctionClient;
import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.RoomResponse;
import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.entity.UserRole;
import com.klef.ms.sdp.exception.UserNotFoundException;
import com.klef.ms.sdp.repository.UserRepository;
import com.klef.ms.sdp.security.JwtUtil;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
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
                .balance(10000L)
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
    public UserResponse getUserByEmail(String email) {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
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
    public UserResponse userLogin(LoginRequest request) {

         Optional<User> optionalUser = repository.findByEmail(request.getEmail());
                if(optionalUser.isEmpty()) {
                	throw new RuntimeException("Invalid email or password");
                }
                	
                User user = optionalUser.get();

        if (!passwordEncoder.matches(request.getPassword(),user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        UserDetails userDetails =
                loadUserByUsername(user.getEmail());

        String token =
                jwtUtil.generateToken(userDetails , user.getId() );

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
	@CircuitBreaker(name="AuctionService" ,
	fallbackMethod = "AuctionServiceFallBackString")
	public RoomResponse createRoom(CreateRoomRequest cr) 
	{
		return auctionclient.createRoom(cr);
	}

	
	public RoomResponse AuctionServiceFallBackString(CreateRoomRequest cr ,Throwable throwable) {
		System.out.println("AuctionService is not available ");
//		RoomResponse r = new RoomResponse();
//		r = null;
		return null;
	}
	
	@Override
	public UserDetails loadUserByUsername(String username ) {

	    User user = repository.findByEmail(username)
	            .orElseThrow(() ->
	                    new UsernameNotFoundException(
	                            "User not found with email: " + username));

	    return org.springframework.security.core.userdetails.User
	            .withUsername(user.getEmail())
	            .password(user.getPassword())
	            .authorities(
	                    new SimpleGrantedAuthority(
	                            "ROLE_" + user.getRole().name()
	                    )
	            )
	            .build();
	}

	@CircuitBreaker(
		    name = "AuctionService",
		    fallbackMethod = "updateRoomFallback"
		)
		public RoomResponse updateRoom(
		        CreateRoomRequest cr,
		        Long id) {

		    return auctionclient.updateRoom(cr, id);
		}

		public RoomResponse updateRoomFallback(
		        CreateRoomRequest cr,
		        Long id,
		        Throwable throwable) {

		    System.out.println("AuctionService is not available");
		    return null;
		}
	
	
	@Override
	@CircuitBreaker(name="AuctionService"
	, fallbackMethod = "AuctionServiceFallBack")
	public List<RoomResponse> displayAllRooms() {
		return auctionclient.displayAllRooms();
//		return null;
	}
	
	public List<RoomResponse> AuctionServiceFallBack(Throwable throwable) {
		System.out.println("Auction service  unavaialble for a while ");
		return Collections.emptyList();
		
	}

	@Override
	public List<UserResponse> getUsers() {
	    return repository.findByRole(UserRole.USER)
	            .stream()
	            .map(user -> {
	                UserResponse response = new UserResponse();
	                response.setId(user.getId());
	                response.setName(user.getName());
	                response.setEmail(user.getEmail());
	                response.setContact(user.getContact());
	                response.setRole(user.getRole());
	                return response;
	            })
	            .toList();
	}

	public User getUser(Long id) {
	    Optional<User> container = repository.findById(id);

	    if (container.isEmpty()) {
	        throw new UserNotFoundException("User not found with id: " + id);
	    }

	    User u = container.get();
	    return u;
	}
	
	@Override
	public Long getUserBalance(Long id) {
				User u = getUser(id);
				return u.getBalance();
	}

	@Override
	public Long deductAmount(Long id, Long amount) {

	    int result = repository.deductBalance(id, amount);

	    if (result == 0) {
	        throw new RuntimeException(
	            "User not found or insufficient balance"
	        );
	    }

	    return getUserBalance(id);
	}

	@Override
	public Long SetBalance(Long id) {

	    getUser(id); // Verify that the user exists

	    int result = repository.setBalance(10000L, id);

	    if (result == 0) {
	        throw new RuntimeException("Failed to set user balance");
	    }

	    return getUserBalance(id);
	}
	
		
	
}
