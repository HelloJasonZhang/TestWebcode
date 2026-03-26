package com.jifeng.noise.repository;

import com.jifeng.noise.model.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {
    List<RolePermission> findByRole(String role);
    Optional<RolePermission> findByRoleAndPermission(String role, String permission);
    void deleteByRoleAndPermission(String role, String permission);
}
