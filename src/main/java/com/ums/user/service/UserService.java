package com.ums.user.service;

import com.ums.user.dto.OrderResponse;
import com.ums.user.dto.UserRequest;
import com.ums.user.dto.UserResponse;
import com.ums.user.dto.UserWithOrdersResponse;
import com.ums.user.exception.UserNotFoundException;
import com.ums.user.model.User;
import com.ums.user.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor //Lombok- No need to write constructor for constructor Injection
@Service
public class UserService {

    private final UserRepository userRepository;
    //private final WebClient webClient; //use without Eureka
    private final WebClient.Builder webClientBuilder;
    /**@Autowired
    private PasswordEncoder passwordEncoder;**/

   /**
    // constructor Injection
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }**/

   //LOGIN
   /**public UserResponse registerUser(UserRequest request) {

       // 🔹 Check if user already exists
       if (userRepository.findByEmail(request.getEmail()).isPresent()) {
           throw new RuntimeException("User already exists");
       }

       // 🔹 Create new user
       User user = new User();
       user.setEmail(request.getEmail());

       // 🔐 Encrypt password
       user.setPassword(passwordEncoder.encode(request.getPassword()));

       // 🔹 Save user
       User savedUser = userRepository.save(user);

       // 🔹 Convert to response
       UserResponse response = new UserResponse();
       response.setId(savedUser.getId());
       response.setEmail(savedUser.getEmail());

       return response;
   }**/
    // CREATE
    public UserResponse createUser(UserRequest newUser) {
        User user = new User();
        //user.setId(idCounter++);
        user.setName(newUser.getName());
        user.setEmail(newUser.getEmail());
        User saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail());
    }

    // READ ALL
    public List<UserResponse> getAllUsers() {
        List<User> usersList = userRepository.findAll();
        return usersList.stream()
        .map(user-> new UserResponse(user.getId(), user.getName(), user.getEmail()))
        .toList();
    }

    // READ BY ID
    @Cacheable(value = "users", key = "#id")
    public UserResponse getUser(Long id) {
        User user= userRepository.findById(id).orElseThrow(()->new UserNotFoundException("User Not Found with id:"+ id));
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
    //get User With Orders List
  //  @Cacheable(value = "users", key = "'user-orders-' + #id", unless = "#result == null")
    @RateLimiter(name = "orderService", fallbackMethod = "rateLimitFallback")
    @Retry(name = "orderService")
    @CircuitBreaker(name = "orderService", fallbackMethod = "fallbackOrders")
    public UserWithOrdersResponse getUserWithOrders(Long id) {
        System.out.println("Fetching from DB...");
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        //List orders = webClient.get() //used without Eureka
        List<OrderResponse> orders = webClientBuilder.build()
                .get()
                .uri("http://ORDER-SERVICE/orders/user/" + id)
                .retrieve()
                .bodyToFlux(OrderResponse.class)
                .collectList()
                .block();
        System.out.println("Orders: " + orders);
        return UserWithOrdersResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .orders(orders)
                .build();
    }
    public UserWithOrdersResponse rateLimitFallback(Long id, Exception ex) {

        return UserWithOrdersResponse.builder()
                .id(id)
                .name("Rate limit exceeded")
                .email("Try again later")
                .orders(List.of())
                .build();
    }
    public UserWithOrdersResponse fallbackOrders(Long id, Exception ex) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return UserWithOrdersResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .orders(List.of()) // empty list instead of failure
                .build();
    }

    // UPDATE User
    @CachePut(value = "users", key = "#id")
    public UserResponse updateUser(Long id, UserRequest userRequest) {

        User user = new User(id, userRequest.getName(), userRequest.getEmail());
        User updateUser= userRepository.update(id, user);

        if (updateUser==null) {
            throw new UserNotFoundException("User Doesnot Exist!");
        }
        return new UserResponse(updateUser.getId(), updateUser.getName(), updateUser.getEmail());
    }

    // DELETE
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        userRepository.delete(id);
    }
}