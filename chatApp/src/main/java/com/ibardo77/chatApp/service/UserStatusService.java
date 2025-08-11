package com.ibardo77.chatApp.service;

import com.ibardo77.chatApp.model.User;
import com.ibardo77.chatApp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserStatusService {

    private final UserRepository userRepository;

    public UserStatusService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Transactional
    public void markOnline(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setOnline(true);
        userRepository.save(user);
    }

    @Transactional
    public void markOffline(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setOnline(false);
        userRepository.save(user);
    }
}

