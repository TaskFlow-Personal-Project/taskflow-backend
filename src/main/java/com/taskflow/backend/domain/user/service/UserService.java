package com.taskflow.backend.domain.user.service;

import com.taskflow.backend.domain.user.dto.request.PasswordUpdateRequest;
import com.taskflow.backend.domain.user.dto.request.UserUpdateRequest;
import com.taskflow.backend.domain.user.dto.response.UserMeResponse;
import com.taskflow.backend.domain.user.entity.User;
import com.taskflow.backend.domain.user.repository.UserRepository;
import com.taskflow.backend.global.exception.BusinessException;
import com.taskflow.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserMeResponse getMyInfo(Long userId) {
        User user = getUserById(userId);

        return UserMeResponse.from(user);
    }

    @Transactional
    public UserMeResponse updateMyInfo(Long userId, UserUpdateRequest request) {
        User user = getUserById(userId);

        validateCurrentPassword(request.currentPassword(), user.getPassword());
        validateEmailDuplicate(request.email(), user.getId());

        user.updateProfile(request.name(), request.email());

        return UserMeResponse.from(user);
    }

    @Transactional
    public void updatePassword(Long userId, PasswordUpdateRequest request) {
        User user = getUserById(userId);

        validateCurrentPassword(request.currentPassword(), user.getPassword());

        String encodedPassword = passwordEncoder.encode(request.newPassword());

        user.updatePassword(encodedPassword);
    }

    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private void validateCurrentPassword(String currentPassword, String encodedPassword) {
        if (!passwordEncoder.matches(currentPassword, encodedPassword)) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }
    }

    private void validateEmailDuplicate(String email, Long userId) {
        if (userRepository.existsByEmailAndIdNot(email, userId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
    }
}