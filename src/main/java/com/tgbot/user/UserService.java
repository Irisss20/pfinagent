package com.tgbot.user;

import com.tgbot.ai.AiService;
import com.tgbot.message.MessageService;
import com.tgbot.side.enums.ModelToUserResponseState;
import com.tgbot.side.enums.UserSubscriptionState;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.side.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserStateService userStateService;
    private final MessageService messageService;

    @Transactional
    public <T extends Number> void userFirstTimeState(Long id, T unixTime) {
        UserEntity user = userRepository.findByUserId(id).orElse(new UserEntity());
        user.setUserId(id);
        user.setJoinedAt(TimeUtil.convertTimeToOffsetDateTime(unixTime));
        user.setUsabilityState(UserUsabilityState.SIGN_UP_STAGE);
        user.setSubscriptionState(UserSubscriptionState.UNDEFINED);
        saveToRepo(user);
        log.info("Пользователь отслеживается...");
    }
    // ПОКА ЧТО НЕВАЛИДНЫЙ МЕТОД
//    @Transactional
//    public void registerUser(Long id, String name, BigDecimal amountOfMoney){
//        UserEntity user = userRepository.findByUserId(id).orElseThrow();
//        UserProfileEntity userProfile = userProfileRepository.findByUser_UserId(id).orElse(new UserProfileEntity());
//        userProfile.setUser(user);
//        userProfile.setBalance(amountOfMoney);
//        userProfileRepository.save(userProfile);
//        user.setUsabilityState(UserUsabilityState.REGISTERED);
//        log.info("Профиль создан для {}", id);
//    }

    @Transactional
    public void saveUserCity(Long id, String city, UserUsabilityState state){
        UserEntity user = getUserById(id);
        user.setTimezoneId(city);
        userStateService.changeUserState(id, state);
        saveToRepo(user);
    }

    @Transactional
    public void registerUserName(Long id, String name, UserUsabilityState state) {
        UserEntity user = getUserById(id);
        UserProfileEntity userProfile = userProfileRepository.findByUser_UserId(id).orElse(new UserProfileEntity());
        userProfile.setFirstName(name);
        userProfile.setUser(user);
        userStateService.changeUserState(id, state);
        userProfileRepository.save(userProfile);
    }

    @Transactional
    public void registerUserEmail(Long id, String email, UserUsabilityState state) {
        UserEntity user = getUserById(id);
        UserProfileEntity userProfile = userProfileRepository.findByUser_UserId(id).orElseThrow();
        userProfile.setEmail(email);
        userProfile.setUser(user);
        userStateService.changeUserState(id, state);
        userProfileRepository.save(userProfile);
    }

    @Transactional
    public void deleteUserFingerprint(Long id) {
        userRepository.deleteById(id);
    }


    public UserEntity getUserById(Long id){
        return userRepository.findByUserId(id).orElseThrow();
    }

    public void saveToRepo(UserEntity user){
        userRepository.save(user);
    }

    public boolean ifUserExists(Long id) {
        return userRepository.existsById(id);
    }

    public boolean ifEmailExists(String text) {
        return userProfileRepository.existsByEmail(text);
    }

}
