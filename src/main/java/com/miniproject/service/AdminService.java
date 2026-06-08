package com.miniproject.service;

import com.miniproject.entity.AppUser;
import com.miniproject.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    private final UserRepository userRepository;
    private final AuthService authService;

    @Transactional
    public void forceLogout(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tài khoản"));

        authService.revokeAllValidTokens(user);

        log.info("ADMIN đã force logout userId={}", userId);
    }

    @Transactional
    public void lockUser(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tài khoản"));

        user.setActive(false);
        authService.revokeAllValidTokens(user);

        log.info("ADMIN đã khóa tài khoản userId={}", userId);
    }

    @Transactional
    public void unlockUser(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tài khoản"));

        user.setActive(true);

        log.info("ADMIN đã mở khóa tài khoản userId={}", userId);
    }
}
