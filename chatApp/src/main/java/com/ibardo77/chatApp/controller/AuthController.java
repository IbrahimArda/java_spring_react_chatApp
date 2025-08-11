package com.ibardo77.chatApp.controller;


import com.ibardo77.chatApp.dto.LoginDto;
import com.ibardo77.chatApp.model.User;
import com.ibardo77.chatApp.repository.UserRepository;
import com.ibardo77.chatApp.response.ApiResponse;
import com.ibardo77.chatApp.response.JwtResponse;
import com.ibardo77.chatApp.security.jwt.JwtUtils;
import com.ibardo77.chatApp.security.user.ChatUserDetails;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {


    private final AuthenticationManager authenticationManager;

    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager, JwtUtils jwtUtils, UserRepository userRepository){
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
    }

@PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginDto loginDto){
        try {

            //Kullanıcıyı email ile getir.

            Optional<User>  optionalUser = userRepository.findByEmail(loginDto.getEmail());

            if (optionalUser.isEmpty()){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse("Kullanıcı bulunamadı!",null));
            }

            User user = optionalUser.get();

            //kullanıcının email doğrulanmamışsa girişe izin verme!
            if(!user.isVerified()){
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse("Lutfen once e- postayı dogruaala", null));

            }




            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(
                            loginDto.getEmail(),
                            loginDto.getPassword()
                    ));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateTokenForUser(authentication);
            ChatUserDetails userDetails = (ChatUserDetails) authentication.getPrincipal();
            JwtResponse jwtResponse = new JwtResponse(userDetails.getId(), jwt);
            return ResponseEntity.ok(new ApiResponse("Login succesful!", jwtResponse));



        }
        catch (AuthenticationException e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse(e.getMessage(), null));
        }
        }


}
