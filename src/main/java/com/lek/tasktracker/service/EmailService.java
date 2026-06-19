package com.lek.tasktracker.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendTaskAssignedEmail(String to, String taskTitle) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("New task assigned: " + taskTitle);
        message.setText("Hello,\n\nYou have been assigned a new task: \""
                + taskTitle + "\".\n\nTask Tracker");
        mailSender.send(message);
    }
}
