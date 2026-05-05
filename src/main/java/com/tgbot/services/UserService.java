package com.tgbot.services;

import com.tgbot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    private  boolean checkUserExists(Long userId){
        if(userRepository.existsById(userId)){
            System.out.println("User is in the DB");
            return true;
        }
            System.out.println("User is NOT in the DB");
            return false;
    }

    public void handleUserMessage(Long userId){
        if(checkUserExists(userId)){
            System.out.println("Access");
        }
        System.out.println("Pay for using...");
    }
}
