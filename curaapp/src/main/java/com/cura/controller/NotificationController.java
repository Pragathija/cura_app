package com.cura.controller;

import com.cura.model.Notification;
import com.cura.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/{role}/{id}")
    public List<Notification> getUserNotifications(@PathVariable String role, @PathVariable Long id) {
        return notificationService.getNotificationsForUser(id, role.toUpperCase());
    }

    @GetMapping("/{role}/{id}/unread")
    public List<Notification> getUnreadUserNotifications(@PathVariable String role, @PathVariable Long id) {
        return notificationService.getUnreadNotificationsForUser(id, role.toUpperCase());
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Notification> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    @PatchMapping("/{role}/{id}/read-all")
    public ResponseEntity<Void> markAllAsRead(@PathVariable String role, @PathVariable Long id) {
        notificationService.markAllAsRead(id, role.toUpperCase());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/cleanup-stale")
    public ResponseEntity<String> cleanupStaleNotifications() {
        notificationService.cleanupStaleNotifications();
        return ResponseEntity.ok("Stale notifications removed.");
    }
}
