package com.ibardo77.chatApp.controller;

import com.ibardo77.chatApp.dto.UserDto;
import com.ibardo77.chatApp.dto.UserDto1;
import com.ibardo77.chatApp.mapper.UserMapper;
import com.ibardo77.chatApp.model.User;
import com.ibardo77.chatApp.repository.UserRepository;
import com.ibardo77.chatApp.response.ApiResponse;
import com.ibardo77.chatApp.security.user.ChatUserDetails;
import com.ibardo77.chatApp.service.EmailService;
import com.ibardo77.chatApp.service.UserService;
import com.ibardo77.chatApp.service.VerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final VerificationService verificationService;
    private final EmailService emailService;
    private final UserRepository userRepository;


    public UserController(UserService userService, VerificationService verificationService, EmailService emailService, UserRepository userRepository) {
        this.userService = userService;
        this.verificationService = verificationService;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }


    @PostMapping("/create")
    public ResponseEntity<ApiResponse> createAccount(@Valid @RequestBody UserDto userDto){

        UserDto userDto1 = userService.createUser(userDto);

        String verificationCode = verificationService.generateVerificationCode(userDto.getEmail());

        emailService.sendVertificationEmail(userDto.getEmail(), verificationCode);

        return ResponseEntity.ok(new ApiResponse("User created successfully! Please enter email code!!!", userDto1));

    }


    //Bu endpointi korumalı yapma sebebimiz, Yani @AuthenticationPrincipal yapma sebebimiz, o endpoint' e sadece giriş yapmış (doğrulanmış)
    //kullanıcıların erişimini sağlamaktır. @AuthenticatinPrincipal anotasyonu sayesinde spring sec, JWT token içindeki kullanıcıyı çözüp
    //otomatik olarak bizim endpoint'imize verir.
    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser(@AuthenticationPrincipal ChatUserDetails userDetails) {
        User user = userService.getUserById(userDetails.getId());
        UserDto dto = UserMapper.toDto(user);
        return ResponseEntity.ok(new ApiResponse("Başarıyla getirildi!",dto));
    }


    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllUsers(){
        List<UserDto1> userList = userService.getAllUser();
        return ResponseEntity.ok(new ApiResponse("Kullanıcı listesi", userList));
    }




}
