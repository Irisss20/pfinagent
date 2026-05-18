package com.tgbot.user;

import com.tgbot.ai.AiService;
import com.tgbot.side.enums.UserSubscriptionState;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.side.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final AiService aiService;

    @Transactional
    public <T extends Number> void userFirstTimeState(Long id, T unixTime) {
        UserEntity user = userRepository.findByUserId(id).orElse(new UserEntity());
        user.setUserId(id);
        user.setJoinedAt(TimeUtil.convertTimeToOffsetDateTime(unixTime));
        user.setUsabilityState(UserUsabilityState.SIGN_UP_STAGE);
        user.setSubscriptionState(UserSubscriptionState.UNDEFINED);
        userRepository.save(user);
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
    public void registerUserCity(Long id, String text, UserUsabilityState state){
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        String city = aiService.extrudeTimezone(text);
        if (!city.equalsIgnoreCase("denied")){
            user.setTimezoneId(city);
            changeUserState(id, UserUsabilityState.REGISTERED);
            userRepository.save(user);
        }
    }

    @Transactional
    public void registerUserName(Long id, String name, UserUsabilityState state) {
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        UserProfileEntity userProfile = userProfileRepository.findByUser_UserId(id).orElse(new UserProfileEntity());
        userProfile.setFirstName(name);
        userProfile.setUser(user);
        changeUserState(id, state);
        userProfileRepository.save(userProfile);
    }

    @Transactional
    public void registerUserEmail(Long id, String email, UserUsabilityState state) {
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        UserProfileEntity userProfile = userProfileRepository.findByUser_UserId(id).orElseThrow();
        userProfile.setEmail(email);
        userProfile.setUser(user);
        changeUserState(id, state);
        userProfileRepository.save(userProfile);
    }

    @Transactional
    public void deleteUserFingerprint(Long id) {
        userRepository.deleteById(id);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void changeUserState(Long id, UserUsabilityState state) {
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        user.setUsabilityState(state);
    }

    public UserUsabilityState getUserState(Long id) {
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        return user.getUsabilityState();
    }

    public UserUsabilityState newbieState() {
        return UserUsabilityState.NEWBIE;
    }   // первичный ярлык для пользователя в роутинге

    public boolean ifUserExists(Long id) {
        return userRepository.existsById(id);
    }

    public boolean ifEmailExists(String text) {
        return userProfileRepository.existsByEmail(text);
    }

}
