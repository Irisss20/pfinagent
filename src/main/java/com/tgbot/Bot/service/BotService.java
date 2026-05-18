package com.tgbot.Bot.service;

import com.tgbot.side.enums.ModelToUserResponseState;
import com.tgbot.user.UserStateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BotService {
    private final UserStateService userStateService;

    public void toPrevent(Long id){
        userStateService.changeResponseState(id, ModelToUserResponseState.RESPONDING);
    }

    public void toReceive(Long id){
        userStateService.changeResponseState(id, ModelToUserResponseState.WAITING_NEW_MESSAGE);
    }
}
