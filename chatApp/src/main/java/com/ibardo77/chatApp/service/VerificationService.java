package com.ibardo77.chatApp.service;

import com.ibardo77.chatApp.model.VerificationCode;
import com.ibardo77.chatApp.repository.VerificationCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class VerificationService {

@Autowired
    private VerificationCodeRepository codeRepository;

public String generateVerificationCode(String email){

    codeRepository.deleteByEmail(email);

    String code = String.valueOf(new Random().nextInt(900000)+100000);
    VerificationCode vc = new VerificationCode();
    vc.setEmail(email);
    vc.setCode(code);
    vc.setExpirationTime(LocalDateTime.now().plusMinutes(10));
    codeRepository.save(vc);
    return code;
}

public boolean verifyCode(String email, String code){
    Optional<VerificationCode> optional = codeRepository.findByEmail(email);
    if (optional.isEmpty()) {
        return false;
    }

    VerificationCode vc = optional.get();
    return vc.getCode().equals(code) && vc.getExpirationTime().isAfter(LocalDateTime.now());

}
public void deleteCode(String email){
    codeRepository.findByEmail(email).ifPresent(codeRepository::delete);
}

}
