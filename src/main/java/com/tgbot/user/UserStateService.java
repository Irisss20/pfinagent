package com.tgbot.user;

import com.tgbot.message.MessageService;
import com.tgbot.side.enums.ModelToUserResponseState;
import com.tgbot.side.enums.UserUsabilityState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserStateService {
    private final UserRepository userRepository;
    private final MessageService messageService;

    @Transactional
    public void changeResponseState(Long id, ModelToUserResponseState responseState) {
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        user.setResponseState(responseState);
        userRepository.save(user);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void changeUserState(Long id, UserUsabilityState state) {
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        user.setUsabilityState(state);
        userRepository.save(user);
    }

    public UserUsabilityState getUserState(Long id) {
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        return user.getUsabilityState();
    }

    public UserUsabilityState newbieState() {
        return UserUsabilityState.NEWBIE;
    }   // первичный ярлык для пользователя в роутинге

    public UserUsabilityState handleState(Long userId) {
        UserUsabilityState state = userRepository.existsById(userId)
                ? getUserState(userId)
                : newbieState();
        log.info("Юзер {} в стейте {}", userId, state);
        if (state != UserUsabilityState.NEWBIE) {
            UserEntity user = userRepository.findByUserId(userId).orElseThrow();
            if (user.getResponseState() == ModelToUserResponseState.RESPONDING) {
                messageService.sendCustomMessage(userId, "Пожалуйста, подождите, я еще обрабатываю ваш прошлый запрос...");
                return null;
            }
        }
        return state;
    }
}
