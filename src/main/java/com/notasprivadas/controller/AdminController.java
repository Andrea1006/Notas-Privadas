package com.notasprivadas.controller;

import com.notasprivadas.dto.UserResponse;
import com.notasprivadas.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para operaciones administrativas.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }


    /**Obtener la lista de usuarios */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = adminService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**Obtiene todas las notas de un usuario. */
    @GetMapping("/users/{userId}/notes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserNotes(@org.springframework.web.bind.annotation.PathVariable Long userId) {
        return ResponseEntity.ok(adminService.getUserNotes(userId));
    }
}
