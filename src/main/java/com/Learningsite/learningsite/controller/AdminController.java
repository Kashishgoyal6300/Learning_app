package com.Learningsite.learningsite.controller;

import com.Learningsite.learningsite.dto.AdminDto;
import com.Learningsite.learningsite.dto.PendingUserDto;
import com.Learningsite.learningsite.dto.UserSummaryDto;
import com.Learningsite.learningsite.entity.UserEntity;
import com.Learningsite.learningsite.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Dashboard stats
    @GetMapping("/dashboard")
    public AdminDto dashboard() {
        return adminService.getDashboardStats();
    }

    // Pending users (didn't log today)
    @GetMapping("/pending")
    public List<PendingUserDto> pendingUsers() {
        return adminService.getUsersNotLoggedToday();
    }

    // Send reminder to one user
    @PostMapping("/pending/{id}/send")
    public String sendReminderToUser(@PathVariable Long id, @RequestBody(required = false) String body) {
        String subject = "Reminder: add your learning log for today";
        String message = (body == null || body.isBlank()) ? "Please add what you learned today." : body;
        adminService.sendReminderToUser(id, subject, message);
        return "Sent";
    }
    
    // Send reminder to all pending users
    @PostMapping("/pending/send-all")
    public String sendReminderToAll(@RequestBody(required = false) String body) {
        String subject = "Reminder: add your learning log for today";
        String message = (body == null || body.isBlank()) ? "Please add what you learned today." : body;
        adminService.sendReminderToAllPending(subject, message);
        return "Sent to all pending users";
    }
    
    @PostMapping("/change-role")
    public String changeUserRole(@RequestParam String email) {
        return adminService.changeUserRole(email);
        
    }

    @GetMapping("/users")
    public List<UserEntity> getAllUsersForAdmin() {
        return adminService.getAllNormalUsers();
    }

    
}
