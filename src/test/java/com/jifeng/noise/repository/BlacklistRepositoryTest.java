package com.jifeng.noise.repository;

import com.jifeng.noise.model.Blacklist;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BlacklistRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BlacklistRepository blacklistRepository;

    @Test
    void testFindByEmailAndActiveTrue_Found() {
        // Given
        Blacklist blacklist = new Blacklist();
        blacklist.setEmail("blocked@example.com");
        blacklist.setReason("测试黑名单");
        blacklist.setActive(true);
        entityManager.persist(blacklist);
        entityManager.flush();

        // When
        Optional<Blacklist> found = blacklistRepository.findByEmailAndActiveTrue("blocked@example.com");

        // Then
        assertTrue(found.isPresent());
        assertEquals("blocked@example.com", found.get().getEmail());
        assertTrue(found.get().isActive());
    }

    @Test
    void testFindByEmailAndActiveTrue_NotFound() {
        // When
        Optional<Blacklist> found = blacklistRepository.findByEmailAndActiveTrue("clean@example.com");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void testFindByPhoneAndActiveTrue_Found() {
        // Given
        Blacklist blacklist = new Blacklist();
        blacklist.setPhone("13800138000");
        blacklist.setReason("测试黑名单");
        blacklist.setActive(true);
        entityManager.persist(blacklist);
        entityManager.flush();

        // When
        Optional<Blacklist> found = blacklistRepository.findByPhoneAndActiveTrue("13800138000");

        // Then
        assertTrue(found.isPresent());
        assertEquals("13800138000", found.get().getPhone());
    }

    @Test
    void testFindByPhoneAndActiveTrue_NotFound() {
        // When
        Optional<Blacklist> found = blacklistRepository.findByPhoneAndActiveTrue("13900139000");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void testSaveBlacklist() {
        // Given
        Blacklist blacklist = new Blacklist();
        blacklist.setEmail("new@example.com");
        blacklist.setPhone("13800138001");
        blacklist.setReason("新增黑名单");
        blacklist.setActive(true);

        // When
        Blacklist saved = blacklistRepository.save(blacklist);

        // Then
        assertNotNull(saved.getId());
        assertEquals("new@example.com", saved.getEmail());
        assertEquals("13800138001", saved.getPhone());
    }
}
