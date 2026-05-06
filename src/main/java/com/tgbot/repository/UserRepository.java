package com.tgbot.repository;

import com.tgbot.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity>findByUserId(Long id);
    boolean existsByEmail(String email);
}
