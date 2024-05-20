package com.example.backend.Email;

import com.example.backend.Benutzer.Benutzer;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
@AllArgsConstructor
public class FriendRequestEmailService {
@Autowired

    private final JavaMailSender mailSender;

    public void sendFriendshipRequestEmail(Benutzer receiverUser, Benutzer sender) {
        String acceptLink = "http://localhost:4200/acceptRequest?senderId=" + sender.getId() + "&receiverId=" + receiverUser.getId();
        String rejectLink = "http://localhost:4200/rejectRequest?senderId=" + sender.getId() + "&receiverId=" + receiverUser.getId();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("gruppe.m1234@gmail.com");
        message.setTo(receiverUser.getEmail());
        message.setSubject("Freundschaftsanfrage erhalten");
        message.setText("Hallo " + receiverUser.getVorname() + ",\n\nDu hast eine Freundschaftsanfrage erhalten.\n\n"
                + "Akzeptiere die Anfrage: " + acceptLink + "\n"
                + "Lehne die Anfrage ab: " + rejectLink);

        System.out.println("Freundschaftsanfrage-Email erstellt für: " + receiverUser.getEmail());
        mailSender.send(message);


    }

}
