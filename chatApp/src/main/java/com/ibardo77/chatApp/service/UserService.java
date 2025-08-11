package com.ibardo77.chatApp.service;


import com.ibardo77.chatApp.dto.MessageDto;
import com.ibardo77.chatApp.dto.UserDto;
import com.ibardo77.chatApp.dto.UserDto1;
import com.ibardo77.chatApp.exception.AlreadyExistsException;
import com.ibardo77.chatApp.exception.UserNotFoundException;
import com.ibardo77.chatApp.mapper.UserMapper;
import com.ibardo77.chatApp.model.Message;
import com.ibardo77.chatApp.model.User;
import com.ibardo77.chatApp.repository.MessageRepository;
import com.ibardo77.chatApp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

@Autowired
private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    private final MessageRepository messageRepository;


    public UserService(PasswordEncoder passwordEncoder, UserRepository userRepository, MessageRepository messageRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
    }


    public User getUserById(Long id){
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("kullanıcı bulunamadı!"));
    }




    public UserDto createUser(UserDto userDto){
        if (userRepository.existsByUsername(userDto.getUsername())){
            throw new AlreadyExistsException("user already exists");
        }

        User user = UserMapper.toEntity(userDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User saveduser = userRepository.save(user);
        return UserMapper.toDto(saveduser);

    }


    @Transactional
    public void verifyUserEmail(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new UserNotFoundException("user not found"));
        user.setVerified(true);
        userRepository.save(user);
    }


    public List<UserDto1> getAllUser() {
        List<User> userList = userRepository.findAll();

        return userList.stream()
                .map(UserMapper::toDto1)
                .collect(Collectors.toList());
    }




}
