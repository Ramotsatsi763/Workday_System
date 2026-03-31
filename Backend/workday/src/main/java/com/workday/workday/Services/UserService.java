package com.workday.workday.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.workday.workday.Models.User;
import com.workday.workday.Repositories.UserRepository;

@Service
public class UserService {


    @Autowired
    private UserRepository userRepository;

    public User activateUser(String token) {
        User user = userRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        user.setActive(true);
        return userRepository.save(user);
    }

    public User deactivateUser(String token) {
        User user = userRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        user.setActive(false);
        return userRepository.save(user);
    }
}


