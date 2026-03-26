package com.jifeng.noise.repository;

import com.jifeng.noise.model.NoiseEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NoiseEventRepository extends JpaRepository<NoiseEvent, Long> {
    
    @Query("SELECT n FROM NoiseEvent n WHERE n.address = :address AND n.noiseType = :noiseType AND n.createdAt >= :timeLimit AND n.isDuplicate = false")
    List<NoiseEvent> findPotentialDuplicates(
        @Param("address") String address, 
        @Param("noiseType") String noiseType, 
        @Param("timeLimit") LocalDateTime timeLimit
    );

    List<NoiseEvent> findByReporterId(Long reporterId);
    List<NoiseEvent> findByAssigneeId(Long assigneeId);
    
    // 查找所有合并到指定主事件的子事件
    List<NoiseEvent> findByParentEventId(Long parentEventId);
}
