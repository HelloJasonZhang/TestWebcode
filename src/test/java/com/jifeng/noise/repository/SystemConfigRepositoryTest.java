package com.jifeng.noise.repository;

import com.jifeng.noise.model.SystemConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class SystemConfigRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    @Test
    void testFindByConfigKey_Found() {
        // Given
        SystemConfig config = new SystemConfig();
        config.setConfigKey("test.key");
        config.setConfigValue("test value");
        config.setDescription("测试配置");
        entityManager.persist(config);
        entityManager.flush();

        // When
        Optional<SystemConfig> found = systemConfigRepository.findByConfigKey("test.key");

        // Then
        assertTrue(found.isPresent());
        assertEquals("test.key", found.get().getConfigKey());
        assertEquals("test value", found.get().getConfigValue());
    }

    @Test
    void testFindByConfigKey_NotFound() {
        // When
        Optional<SystemConfig> found = systemConfigRepository.findByConfigKey("nonexistent.key");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void testSaveConfig() {
        // Given
        SystemConfig config = new SystemConfig();
        config.setConfigKey("new.config");
        config.setConfigValue("new value");
        config.setDescription("新配置");

        // When
        SystemConfig saved = systemConfigRepository.save(config);

        // Then
        assertNotNull(saved.getId());
        assertEquals("new.config", saved.getConfigKey());
        assertEquals("new value", saved.getConfigValue());
    }

    @Test
    void testUpdateConfig() {
        // Given
        SystemConfig config = new SystemConfig();
        config.setConfigKey("update.key");
        config.setConfigValue("old value");
        SystemConfig saved = entityManager.persist(config);
        entityManager.flush();

        // When
        saved.setConfigValue("new value");
        SystemConfig updated = systemConfigRepository.save(saved);
        entityManager.flush();

        // Then
        SystemConfig found = entityManager.find(SystemConfig.class, saved.getId());
        assertEquals("new value", found.getConfigValue());
    }
}
