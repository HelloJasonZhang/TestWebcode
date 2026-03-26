package com.jifeng.noise.repository;  
import com.jifeng.noise.model.Notification;  
import org.springframework.data.jpa.repository.JpaRepository;  
import java.util.List;  
public interface NotificationRepository extends JpaRepository<Notification, Long> {  
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);  
    long countByUserIdAndIsReadFalse(Long userId);  
} 
