package com.workday.workday.Controllers;

import com.workday.workday.Models.SuccessfulLogin;
import com.workday.workday.Models.SuccessfulLogout;
import com.workday.workday.Models.SuccessfulRegistration;
import com.workday.workday.Models.User;
import com.workday.workday.Repositories.UserRepository;
import com.workday.workday.Services.UserService;
//import com.workday.workday.request.LoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;
//import java.util.List;
import java.util.Optional;
import java.util.UUID;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/users")
public class UserController 
{

     @Autowired
    private UserRepository userRepository;

    // Login endpoint
    @PostMapping(path = "/login", produces = "application/json")
    public ResponseEntity<?> login(@RequestBody User request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty()) return ResponseEntity.badRequest().body("User not found");

        User user = userOpt.get();
        if (!request.getPassword().equals(user.getPassword()))
            return ResponseEntity.badRequest().body("Incorrect password");

        String token = UUID.randomUUID().toString();
        user.setToken(token);

        SuccessfulLogin successfullogin = new SuccessfulLogin();
        successfullogin.setMessage("Successfully logged in"); 
        successfullogin.setStatus(0); 
        successfullogin.setToken(token); 

        userRepository.save(user);
        //return ResponseEntity.ok("Login successful. Token: " + token); 
        return ResponseEntity.ok(successfullogin);
    }
     //registration endpoint
    @PostMapping(path = "/register", produces = "application/json")
    public ResponseEntity<?> register(@RequestBody User user) 
    {
        if (userRepository.findByEmail(user.getEmail()).isPresent())
            return ResponseEntity.badRequest().body("Email already exists");

        SuccessfulRegistration successfulregistration = new SuccessfulRegistration();
        successfulregistration.setMessage("User registered successfully");
        successfulregistration.setStatus(0);
        
        userRepository.save(user);
        return ResponseEntity.ok(successfulregistration);
    }
     //logout endpoint 
    @PostMapping(path = "/logout", produces = "application/json")
    public ResponseEntity<?> logout(@RequestBody User request) 
    {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
         if (userOpt.isEmpty()) return ResponseEntity.badRequest().body("User not found");

         SuccessfulLogout successfullogout = new SuccessfulLogout();
         successfullogout.setMessage("successfully logged out");
         successfullogout.setStatus(0);

        User user = userOpt.get();
        user.setToken(null);
        userRepository.save(user);

    return ResponseEntity.ok(successfullogout);
    }

    @GetMapping("/status")
        public ResponseEntity<?> getUserStatus(@RequestParam String token) 
        {
            User user = userRepository.findByToken(token).orElse(null); 
            if (user == null) {
                return ResponseEntity.badRequest().body("Invalid token");
            }

            Map<String, Object> response = new HashMap<>();
            response.put("active", user.isActive()); // true or false
        return ResponseEntity.ok(response);
         }

    @Autowired
    private UserService userService;

    @PutMapping("/activate")
    public ResponseEntity<?> activate(@RequestParam String token) 
    {
        User updated = userService.activateUser(token);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/deactivate")
    public ResponseEntity<?> deactivate(@RequestParam String token) 
    {
        User updated = userService.deactivateUser(token);
        return ResponseEntity.ok(updated);
    }
}



