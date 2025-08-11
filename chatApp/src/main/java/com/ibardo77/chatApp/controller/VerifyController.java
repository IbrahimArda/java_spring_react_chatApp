package com.ibardo77.chatApp.controller;

import com.ibardo77.chatApp.dto.VerificationDto;
import com.ibardo77.chatApp.response.ApiResponse;
import com.ibardo77.chatApp.service.UserService;
import com.ibardo77.chatApp.service.VerificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/verify")
public class VerifyController {

    private final VerificationService verificationService;
    private final UserService userService;

    public VerifyController(VerificationService verificationService, UserService userService) {
        this.verificationService = verificationService;
        this.userService = userService;
    }


    @PostMapping("/email")
    public ResponseEntity<ApiResponse> verifyEmail(@RequestBody VerificationDto verificationDto){
        boolean isValid = verificationService.verifyCode(verificationDto.getEmail(), verificationDto.getCode());

        if (!isValid){
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("kod geçersiz veya süresi dolmuş!!!", null));
        }

        //kullanıcıyı verify true yapıcaz
        userService.verifyUserEmail(verificationDto.getEmail());

            //doğrulama kodunu sil opsiyonelmiş!
        verificationService.deleteCode(verificationDto.getEmail());

        return ResponseEntity.ok(new ApiResponse("Email başarıyla doğrulandı!!", null));

    }

}
