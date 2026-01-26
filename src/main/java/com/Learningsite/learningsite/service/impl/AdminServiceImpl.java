package com.Learningsite.learningsite.service.impl;

import com.Learningsite.learningsite.dto.*;
import com.Learningsite.learningsite.entity.AdminEntity;
import com.Learningsite.learningsite.entity.UserEntity;
import com.Learningsite.learningsite.repository.UserRepository;
import com.Learningsite.learningsite.repository.AdminRepository;
import com.Learningsite.learningsite.repository.LearningLogRepository;
import com.Learningsite.learningsite.service.AdminService;
import com.Learningsite.learningsite.service.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {
    @Autowired
    private UserRepository userRepo;

    @Autowired
    private AdminRepository adminRepository; 
    
    @Autowired
    private LearningLogRepository logRepo;

    @Autowired
    private MailService mailService;

    @Override
    public AdminDto getDashboardStats() {
        long total = userRepo.count();
        LocalDate today = LocalDate.now();

        // use repository query that returns distinct userIds who logged today
        List<Long> usersWhoLoggedToday = logRepo.findDistinctUserIdsByDate(today);

        long logged = usersWhoLoggedToday.size();
        long notLogged = Math.max(0, total - logged);
        return new AdminDto(total, logged, notLogged);
    }

    @Override
    public List<PendingUserDto> getUsersNotLoggedToday() {
        LocalDate today = LocalDate.now();
        List<Long> loggedUserIds = logRepo.findDistinctUserIdsByDate(today);

        // if none logged today, return all users
        List<UserEntity> pending = loggedUserIds.isEmpty()
                ? userRepo.findAll()
                : userRepo.findUsersWhoDidNotLogToday(loggedUserIds);

        return pending.stream()
                .map(u -> new PendingUserDto(u.getId(), u.getName(), u.getEmail()))
                .collect(Collectors.toList());
    }

    @Override
    public void sendReminderToUser(Long userId, String subject, String body) {
        UserEntity user = userRepo.findById(userId).orElseThrow();
        String personalized = "Hi " + user.getName() + ",\n\n" + body;
        mailService.sendReminder(user.getEmail(), subject, personalized);
    }

    @Override
    public void sendReminderToAllPending(String subject, String body) {
        List<PendingUserDto> pending = getUsersNotLoggedToday();
        for (PendingUserDto p : pending) {
            mailService.sendReminder(p.getEmail(), subject, "Hi " + p.getName() + ",\n\n" + body);
        }
    }
    
    @Override
    public String changeUserRole(String email) {

        UserEntity user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("ADMIN".equals(user.getRole())) {
            user.setRole("USER");
            userRepo.save(user);
            return "Admin to user successfully";
        }
        else {
        	user.setRole("ADMIN");
        	userRepo.save(user);
        	return "user change to admin successfully";
        }
        
    }

    @Override
    public List<UserEntity> getAllNormalUsers() {

        return  userRepo.findAll();
                
      
    }

    
    
}
