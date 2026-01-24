package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.config.TestConfig;
import com.azheng.flink.platform.common.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 用户仓库测试
 */
@SpringBootTest(classes = TestConfig.class)
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {
    
    @Autowired
    private UserRepository userRepository;
    
    @Test
    void shouldSaveAndFindUser() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .passwordHash("hashedpassword")
                .build();
        
        // When
        User savedUser = userRepository.save(user);
        
        // Then
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("testuser");
        assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUpdatedAt()).isNotNull();
    }
    
    @Test
    void shouldFindByUsername() {
        // Given
        User user = User.builder()
                .username("findme")
                .email("findme@example.com")
                .passwordHash("hashedpassword")
                .build();
        userRepository.save(user);
        
        // When
        Optional<User> found = userRepository.findByUsername("findme");
        
        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("findme@example.com");
    }
    
    @Test
    void shouldFindByEmail() {
        // Given
        User user = User.builder()
                .username("emailtest")
                .email("email@test.com")
                .passwordHash("hashedpassword")
                .build();
        userRepository.save(user);
        
        // When
        Optional<User> found = userRepository.findByEmail("email@test.com");
        
        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("emailtest");
    }
    
    @Test
    void shouldCheckUsernameExists() {
        // Given
        User user = User.builder()
                .username("existstest")
                .email("exists@test.com")
                .passwordHash("hashedpassword")
                .build();
        userRepository.save(user);
        
        // When & Then
        assertThat(userRepository.existsByUsername("existstest")).isTrue();
        assertThat(userRepository.existsByUsername("nonexistent")).isFalse();
    }
    
    @Test
    void shouldSearchByUsernameOrEmail() {
        // Given
        User user1 = User.builder()
                .username("searchuser1")
                .email("search1@example.com")
                .passwordHash("hashedpassword")
                .build();
        User user2 = User.builder()
                .username("testuser2")
                .email("search2@example.com")
                .passwordHash("hashedpassword")
                .build();
        userRepository.save(user1);
        userRepository.save(user2);
        
        // When
        Page<User> results = userRepository.searchByUsernameOrEmail("search", PageRequest.of(0, 10));
        
        // Then
        assertThat(results.getContent()).hasSize(2);
        assertThat(results.getContent()).extracting(User::getUsername)
                .containsExactlyInAnyOrder("searchuser1", "testuser2");
    }
}