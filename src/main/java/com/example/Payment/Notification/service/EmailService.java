package com.example.Payment.Notification.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    public void sendEmail(String toEmail, String name, String course, Double amount){
        System.out.println("Inside Send Email....");
        SimpleMailMessage mailMessage=new SimpleMailMessage();
        mailMessage.setTo(toEmail);
        mailMessage.setSubject("Payment Successful for "+course);
        mailMessage.setText("Hello "+name+ " thanks for enrolling in "+course
        +". Your Payment of Amount: "+amount+" was Successful..");

        javaMailSender.send(mailMessage);
    }

}
