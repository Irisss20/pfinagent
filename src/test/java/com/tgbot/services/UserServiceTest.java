package com.tgbot.services;

import com.tgbot.entity.UserEntity;
import com.tgbot.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserServiceTest {
    @Autowired
    UserRepository userRepository;

    @Test
    @Transactional
    void toSaveUser(){
        UserEntity userEntity = new UserEntity();
        userEntity.setEmail("test@test.com");
        userEntity.setUserId(1L);
        userEntity.setFirstName("Test Name");

        UserEntity saved =  userRepository.save(userEntity);

        assertThat(saved.getUserId().equals(1L)).isTrue();
        assertThat(saved.getEmail().equals("test@test.com")).isTrue();
    }



}