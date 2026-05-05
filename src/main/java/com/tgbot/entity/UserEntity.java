package com.tgbot.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@RequiredArgsConstructor
@Setter
@Getter
@Table(name="user_table")
public class UserEntity {
    @Id
    private Long userId;

    @Column(name = "email", unique = true, length = 255)
    private String email;

    @Column(name = "first_name")
    private String firstName;

}
