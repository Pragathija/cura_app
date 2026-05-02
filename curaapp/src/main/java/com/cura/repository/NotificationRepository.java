package com.cura.repository;

import com.cura.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientIdAndRecipientRoleOrderByCreatedAtDesc(Long recipientId, String recipientRole);
    List<Notification> findByRecipientIdAndRecipientRoleAndIsReadOrderByCreatedAtDesc(Long recipientId, String recipientRole, boolean isRead);
    
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Query("DELETE FROM Notification n WHERE n.message LIKE :pattern")
    void deleteByMessageLike(String pattern);
}
