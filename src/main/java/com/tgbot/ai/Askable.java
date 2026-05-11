package com.tgbot.ai;

import com.tgbot.side.enums.UserSubscriptionState;

public interface Askable {
    void askAi(Long id, String text, UserSubscriptionState state);
}
