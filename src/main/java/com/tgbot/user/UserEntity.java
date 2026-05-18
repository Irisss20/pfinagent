package com.tgbot.user;

import com.tgbot.side.enums.ModelToUserResponseState;
import com.tgbot.side.enums.UserSubscriptionState;
import com.tgbot.side.enums.UserUsabilityState;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

import java.time.OffsetDateTime;

@Entity
@NoArgsConstructor
@Setter
@Getter
@Table(name="user_table")
public class UserEntity {
    @Id
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    private UserUsabilityState usabilityState;

    @Enumerated(EnumType.STRING)
    private UserSubscriptionState subscriptionState;

    @Enumerated(EnumType.STRING)
    private ModelToUserResponseState responseState;

    @CreationTimestamp(source = SourceType.VM)
    @Column(name = "joined_at", nullable = false)
    private OffsetDateTime joinedAt;

    @Column(name = "timezone_id")
    private String timezoneId;
}
