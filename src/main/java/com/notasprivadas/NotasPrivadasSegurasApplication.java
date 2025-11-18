package com.notasprivadas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Notas Privadas Seguras.
 * 
 * This application provides a secure REST API for managing private notes
 * with dual authentication support (session-based and JWT), role-based
 * access control, and comprehensive security measures including password
 * hashing, brute force protection, and secure HTTP headers.
 */
@SpringBootApplication
public class NotasPrivadasSegurasApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotasPrivadasSegurasApplication.class, args);
    }
}
