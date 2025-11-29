package com.techpg.cpbackend.service;

import com.techpg.cpbackend.entity.User;
import com.techpg.cpbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User updateUser(UUID userId, String name, String avatarUrl, String phoneModel, String osVersion,
            String platform) {
        User user = getUserById(userId);
        if (name != null)
            user.setName(name);
        if (avatarUrl != null)
            user.setAvatarUrl(avatarUrl);
        if (phoneModel != null)
            user.setPhoneModel(phoneModel);
        if (osVersion != null)
            user.setOsVersion(osVersion);
        if (platform != null)
            user.setPlatform(platform);
        return userRepository.save(user);
    }

    public User createUser(UUID userId, String email) {
        User user = new User();
        user.setUserId(userId);
        user.setEmail(email);
        return userRepository.save(user);
    }
}
