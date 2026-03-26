package com.jifeng.noise.repository;

import com.jifeng.noise.model.Grid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GridRepository extends JpaRepository<Grid, Long> {
    List<Grid> findByActiveTrue();
    Optional<Grid> findByGridCode(String gridCode);
    List<Grid> findByManagerId(Long managerId);
}
