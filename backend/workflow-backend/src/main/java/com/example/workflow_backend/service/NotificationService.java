package com.example.workflow_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workflow_backend.dto.NotificationResponse;
import com.example.workflow_backend.entity.Notification;
import com.example.workflow_backend.entity.Task;
import com.example.workflow_backend.entity.User;
import com.example.workflow_backend.exception.ForbiddenException;
import com.example.workflow_backend.exception.ResourceNotFoundException;
import com.example.workflow_backend.repository.NotificationRepository;
import com.example.workflow_backend.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // CREATE NOTIFICATION
    @Transactional
    public void createNotification(
            User recipient,
            Task task,
            String message) {

        if (recipient == null || task == null) {
            throw new IllegalArgumentException(
                    "Recipient and task are required");
        }

        Notification notification = new Notification();
        notification.setUser(recipient);
        notification.setTask(task);
        notification.setMessage(message);
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    // GET ALL NOTIFICATIONS FOR LOGGED-IN USER
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(
            String currentUserEmail) {

        User user = getUser(currentUserEmail);

        return notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET UNREAD NOTIFICATIONS
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(
            String currentUserEmail) {

        User user = getUser(currentUserEmail);

        return notificationRepository
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET UNREAD NOTIFICATION COUNT
    @Transactional(readOnly = true)
    public long getUnreadCount(String currentUserEmail) {

        User user = getUser(currentUserEmail);

        return notificationRepository
                .countByUser_IdAndReadFalse(user.getId());
    }

    // MARK NOTIFICATION AS READ
    @Transactional
    public void markAsRead(
            Long notificationId,
            String currentUserEmail) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found"));

        if (!notification.getUser().getEmail()
                .equals(currentUserEmail)) {

            throw new ForbiddenException(
                    "You are not authorized to access this notification");
        }

        notification.setRead(true);

        notificationRepository.save(notification);
    }

    // FIND USER
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private NotificationResponse convertToResponse(
            Notification notification) {

        NotificationResponse response = new NotificationResponse();

        response.setId(notification.getId());
        response.setTaskId(notification.getTask().getId());
        response.setTaskTitle(notification.getTask().getTitle());
        response.setMessage(notification.getMessage());
        response.setRead(notification.isRead());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }
}