package com.ibardo77.chatApp.service;


import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class EmailService {


    //Bu interface, Spring'in e-posta gönderiminde kullandığı asıl araçtır.
    //SMTP sunucusuna bağlanır ve e-postayı gönderir(ör: Gmail STMP)
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender){
        this.mailSender = mailSender;
    }


    public void sendVertificationEmail(String to, String code){
       //Basit metin içeren e-posta mesajıdır
        SimpleMailMessage message = new SimpleMailMessage();
        //kimden geldiği.(Gmail SMTP'de application.properties'te tanımlı olmalı)
        message.setFrom("doganibrahim.2001@gmail.com");
        //Hedef e-posta adresi
        message.setTo(to);
        //Konu
        message.setSubject("Email doğrulama kodu");
        //Gövde(doğrulama kodu yazılır)
        message.setText("Doğrulama kodu: "+ code);
        mailSender.send(message);
    }





}
