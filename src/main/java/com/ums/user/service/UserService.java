package com.ums.user.service;

import com.ums.user.dto.OrderResponse;
import com.ums.user.dto.UserRequest;
import com.ums.user.dto.UserResponse;
import com.ums.user.dto.UserWithOrdersResponse;
import com.ums.user.exception.UserNotFoundException;
import com.ums.user.model.User;
import com.ums.user.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.hibernate.query.Order;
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

   /**
    // constructor Injection
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
    public UserResponse getUser(Long id) {
        User user= userRepository.findById(id).orElseThrow(()->new UserNotFoundException("User Not Found with id:"+ id));
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
    //get User With Orders List
    @CircuitBreaker(name = "orderService", fallbackMethod = "fallbackOrders")
    public UserWithOrdersResponse getUserWithOrders(Long id) {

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
    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User user = new User(id, userRequest.getName(), userRequest.getEmail());
        User updateUser= userRepository.update(id, user);

        if (updateUser==null) {
            throw new UserNotFoundException("User Doesnot Exist!");
        }
        return new UserResponse(updateUser.getId(), updateUser.getName(), updateUser.getEmail());
    }

    // DELETE
    public void deleteUser(Long id) {
        userRepository.delete(id);
    }
}