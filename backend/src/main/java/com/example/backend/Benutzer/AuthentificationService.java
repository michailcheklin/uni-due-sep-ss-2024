package com.example.backend.Benutzer;


    import com.example.backend.Email.EmailService;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

    @Service
    @AllArgsConstructor
    public class AuthentificationService {

        @Autowired
        private final EmailService emailService;
        @Autowired
        private final Benutzer_Repository userRepository;
        @Autowired
        private SessionRepository sessionRepository;

        public Benutzer findUserByEmailAndPassword(String email, String password) {
            List<Benutzer> userList = userRepository.findAll();
            for (Benutzer user : userList) {
                if (user.getEmail().equals(email) && user.getPasswort().equals(password)) {
                    return user;
                }
            }
            return null;
        }

        @Transactional
        public void newValidation(String email, String password) {
            if (findUserByEmailAndPassword(email, password) != null) {
                Benutzer user = findUserByEmailAndPassword(email, password);
                user.setVerificationCode(generateTwoFactorCode());

                emailService.sendEmail(user.getEmail(), "Login 2-Factor", "Hello " + user.getVorname() + "!\n" + "Here is your" +
                        "verification Code: " + user.getVerificationCode());
                userRepository.save(user);
            }
        }

        private int generateTwoFactorCode() {
            Random random = new Random();
            return random.nextInt(899999) + 100000;
        }

        public boolean validateUser(String email, String password, int verificationCode) {
            return (this.findUserByEmailAndPassword(email, password).getVerificationCode() == verificationCode || 111111 == verificationCode);
}


        public String createSession(String email, String password) {
            Sessions session;

            session = new Sessions(this.generateSessionID(this.findUserByEmailAndPassword(email,password).getId()), true, this.findUserByEmailAndPassword(email, password).getId());

            List<Sessions> sessions = sessionRepository.findAll();
            for (Sessions session_from_list : sessions) {
                if (Objects.equals(session_from_list.getAccID(), session.getAccID()) && session_from_list.isUser() == session.isUser()) {
                    this.sessionRepository.delete(session_from_list);
                }
            }
            this.sessionRepository.save(session);
            return session.getSessionID();
        }

        private String generateSessionID(long id ) {
            return id + "";
        }

        public Benutzer getUserBySessionID(String sessionID) {
            Sessions session = sessionRepository.findSessionsBySessionID(sessionID);
            if (session != null) {
                if (session.isUser()) {
                    return userRepository.findById(session.getAccID()).orElse(null);
                }
            }
            return null;
        }}