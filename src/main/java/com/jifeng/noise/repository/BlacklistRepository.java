package com.jifeng.noise.repository;

import com.jifeng.noise.model.Blacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlacklistRepository extends JpaRepository<Blacklist, Long> {
    Optional<Blacklist> findByPhoneAndActiveTrue(String phone);
    Optional<Blacklist> findByEmailAndActiveTrue(String email);
    boolean existsByPhoneAndActiveTrue(String phone);
    boolean existsByEmailAndActiveTrue(String email);
}
