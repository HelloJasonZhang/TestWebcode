package com.jifeng.noise.repository;

import com.jifeng.noise.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    void testFindByEmail_Found() {
        // Given
        User user = User.builder()
                .email("test@example.com")
                .password("password")
                .name("测试用户")
                .role("RESIDENT")
                .build();
        entityManager.persist(user);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByEmail("test@example.com");

        // Then
        assertTrue(found.isPresent());
        assertEquals("test@example.com", found.get().getEmail());
        assertEquals("测试用户", found.get().getName());
    }

    @Test
    void testFindByEmail_NotFound() {
        // When
        Optional<User> found = userRepository.findByEmail("notfound@example.com");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void testFindByRole() {
        // Given
        User resident1 = User.builder()
                .email("resident1@example.com")
                .password("password")
                .name("居民1")
                .role("RESIDENT")
                .build();
        User resident2 = User.builder()
                .email("resident2@example.com")
                .password("password")
                .name("居民2")
                .role("RESIDENT")
                .build();
        User admin = User.builder()
                .email("admin@example.com")
                .password("password")
                .name("管理员")
                .role("ADMIN")
                .build();
        
        entityManager.persist(resident1);
        entityManager.persist(resident2);
        entityManager.persist(admin);
        entityManager.flush();

        // When
        List<User> residents = userRepository.findByRole("RESIDENT");
        List<User> admins = userRepository.findByRole("ADMIN");

        // Then
        assertEquals(2, residents.size());
        assertEquals(1, admins.size());
        assertTrue(residents.stream().allMatch(u -> "RESIDENT".equals(u.getRole())));
    }

    @Test
    void testSaveUser() {
        // Given
        User user = User.builder()
                .email("newuser@example.com")
                .password("password123")
                .name("新用户")
                .phone("13800138000")
                .role("RESIDENT")
                .build();

        // When
        User saved = userRepository.save(user);

        // Then
        assertNotNull(saved.getId());
        assertEquals("newuser@example.com", saved.getEmail());
        assertEquals("新用户", saved.getName());
    }

    @Test
    void testUpdateUser() {
        // Given
        User user = User.builder()
                .email("update@example.com")
                .password("password")
                .name("旧名字")
                .role("RESIDENT")
                .build();
        User saved = entityManager.persist(user);
        entityManager.flush();

        // When
        saved.setName("新名字");
        saved.setRole("PROPERTY");
        User updated = userRepository.save(saved);
        entityManager.flush();

        // Then
        User found = entityManager.find(User.class, saved.getId());
        assertEquals("新名字", found.getName());
        assertEquals("PROPERTY", found.getRole());
    }

    @Test
    void testDeleteUser() {
        // Given
        User user = User.builder()
                .email("delete@example.com")
                .password("password")
                .name("待删除用户")
                .role("RESIDENT")
                .build();
        User saved = entityManager.persist(user);
        entityManager.flush();
        Long userId = saved.getId();

        // When
        userRepository.deleteById(userId);
        entityManager.flush();

        // Then
        User found = entityManager.find(User.class, userId);
        assertNull(found);
    }
}
