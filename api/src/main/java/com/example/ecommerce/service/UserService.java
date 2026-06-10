package com.example.ecommerce.service;

import com.example.ecommerce.database.repository.UserRepository;
import com.example.ecommerce.domain.user.User;

import jakarta.transaction.Transactional;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public void activateUserByEmail(String email) {
        userRepository.activateByEmail(email);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

}
