package com.miniproject.controller;

import com.miniproject.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/{userId}/force-logout")
    public ResponseEntity<Map<String, String>> forceLogout(@PathVariable Long userId) {
        adminService.forceLogout(userId);

        return ResponseEntity.ok(Map.of("message", "Đã ép tài khoản đăng xuất"));
    }

    @PatchMapping("/{userId}/lock")
    public ResponseEntity<Map<String, String>> lockUser(@PathVariable Long userId) {
        adminService.lockUser(userId);

        return ResponseEntity.ok(Map.of("message", "Đã khóa tài khoản"));
    }

    @PatchMapping("/{userId}/unlock")
    public ResponseEntity<Map<String, String>> unlockUser(@PathVariable Long userId) {
        adminService.unlockUser(userId);

        return ResponseEntity.ok(Map.of("message", "Đã mở khóa tài khoản"));
    }
}
