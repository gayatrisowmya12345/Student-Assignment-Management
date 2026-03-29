package com.example.studenttracker.service;

public interface NotificationService {
    void notifyUser(String email, String phone, String subject, String message);
}
