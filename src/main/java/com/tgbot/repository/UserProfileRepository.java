package com.tgbot.repository;

import com.tgbot.entity.UserEntity;
import com.tgbot.entity.UserProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfileEntity,Long> {
    Optional<UserProfileEntity> findByUser_UserId(Long userId);

    boolean existsByEmail(String email);
}
