package com.tgbot.message;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<MessageEntity, Long> {
    Optional<MessageEntity> findByUser_UserId(Long id);

    List<MessageEntity> getMessageEntityByUser_UserId(Long userUserId);

}
