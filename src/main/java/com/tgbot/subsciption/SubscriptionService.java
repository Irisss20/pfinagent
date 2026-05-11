package com.tgbot.subsciption;

import com.tgbot.side.enums.UserSubscriptionState;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.user.UserEntity;
import com.tgbot.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class SubscriptionService {
    private final UserRepository userRepository;

    @Transactional
    public void changeUserState(Long id, UserSubscriptionState state) {
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        user.setSubscriptionState(state);
    }
}
