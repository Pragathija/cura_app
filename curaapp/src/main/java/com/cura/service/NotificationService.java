package com.cura.service;

import com.cura.model.Notification;
import com.cura.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public Notification createNotification(Long recipientId, String recipientRole, String title, String message, String type) {
        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setRecipientRole(recipientRole);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        return notificationRepository.save(notification);
    }

    public List<Notification> getNotificationsForUser(Long recipientId, String recipientRole) {
        return notificationRepository.findByRecipientIdAndRecipientRoleOrderByCreatedAtDesc(recipientId, recipientRole);
    }
    
    public List<Notification> getUnreadNotificationsForUser(Long recipientId, String recipientRole) {
        return notificationRepository.findByRecipientIdAndRecipientRoleAndIsReadOrderByCreatedAtDesc(recipientId, recipientRole, false);
    }

    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id " + notificationId));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    public void markAllAsRead(Long recipientId, String recipientRole) {
        List<Notification> unread = notificationRepository.findByRecipientIdAndRecipientRoleAndIsReadOrderByCreatedAtDesc(recipientId, recipientRole, false);
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
    }

    public void cleanupStaleNotifications() {
        notificationRepository.deleteByMessageLike("%Patient Patient%");
        notificationRepository.deleteByMessageLike("%A patient%has booked%");
    }
}
