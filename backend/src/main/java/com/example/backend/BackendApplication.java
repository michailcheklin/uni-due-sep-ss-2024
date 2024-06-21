package com.example.backend;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;

@SpringBootApplication
public class BackendApplication {

    @Autowired
    Benutzer_Repository benutzerRepository;

    public static void main(String[] args) {

        SpringApplication.run(BackendApplication.class, args);


    }

    /*
    @Bean
    CommandLineRunner initDB(Benutzer_Repository benutzerRepository){
        return args -> {
            for(int i=1; i<=21; i++){
                Benutzer benutzer = new Benutzer(
                        "test"+i, "Max", "Mustermann",
                        i + "@wiuhfowhfowjfoiwj.com", LocalDate.of(1970, 1, 1), "",
                        false, ""
                );
                benutzerRepository.save(benutzer);

            }
        };

    }
    */

}
