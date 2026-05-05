package com.tgbot.repository;

import com.tgbot.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity>findByUserIdAndEmail(Long Id, String email);
    boolean existsByEmail(String email);
}
