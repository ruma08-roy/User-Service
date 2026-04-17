package com.ums.user.controller;

import com.ums.user.dto.UserRequest;
import com.ums.user.dto.UserResponse;
import com.ums.user.dto.UserWithOrdersResponse;
import com.ums.user.model.User;
import com.ums.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    //@Autowired - Spring automatically injects dependency
    private final UserService userService;

    //Constructor Injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    //LOGIN
    /** @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserRequest request) {
        String token = userService.login(request);

        return ResponseEntity.ok().body(
                java.util.Map.of("token", token)
        );
    }**/
    // CREATE
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest newUser) {
         UserResponse userResponse= userService.createUser(newUser);
        return ResponseEntity.ok(userResponse);
    }
    // REGISTER
    /**@PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest request) {
        UserResponse userResponse = userService.registerUser(request);
        return ResponseEntity.ok(userResponse);
    }**/
    // READ ALL
    @GetMapping
    public List<UserResponse> getAll() {
        return userService.getAllUsers();
    }

    // Get User By Id
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        UserResponse userResponse= userService.getUser(id);
        if (userResponse == null)
            return ResponseEntity.notFound().build();//returns User not found 404 Not Found
        return ResponseEntity.ok(userResponse); // returns User found 200 OK
    }

    //Get Orders By User Id
    @GetMapping("/{id}/orders")
    public ResponseEntity<UserWithOrdersResponse> getUserWithOrders(@PathVariable Long id) {
        UserWithOrdersResponse userWithOrdersResponse = userService.getUserWithOrders(id);
        if (userWithOrdersResponse == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(userWithOrdersResponse);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable Long id, @RequestBody UserRequest userRequest) {
         UserResponse userResponse = userService.updateUser(id, userRequest);
         return ResponseEntity.ok(userResponse);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Deleted");
    }
}