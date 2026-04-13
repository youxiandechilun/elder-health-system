package com.elder.health.controller;

import com.elder.health.dto.LoginDTO;
import com.elder.health.dto.RegisterDTO;
import com.elder.health.entity.SysUser;
import com.elder.health.service.AuthService;
import com.elder.health.util.R;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public R<?> login(@RequestBody @Valid LoginDTO dto) {
        return authService.login(dto);
    }

    @PostMapping("/register")
    public R<?> register(@RequestBody @Valid RegisterDTO dto) {
        return authService.register(dto);
    }

    @GetMapping("/profile")
    public R<?> profile(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        return authService.getProfile(userId);
    }

    @PutMapping("/profile")
    public R<?> updateProfile(HttpServletRequest req, @RequestBody SysUser updates) {
        Long userId = (Long) req.getAttribute("userId");
        return authService.updateProfile(userId, updates);
    }

    @PostMapping("/profile/avatar")
    public R<?> uploadAvatar(HttpServletRequest req, @RequestParam("file") MultipartFile file) {
        Long userId = (Long) req.getAttribute("userId");
        return authService.uploadAvatar(userId, file);
    }

    @PostMapping("/verify-request")
    public R<?> submitVerifyRequest(HttpServletRequest req, @RequestBody java.util.Map<String, Object> body) {
        Long userId = (Long) req.getAttribute("userId");
        return authService.submitVerifyRequest(userId, body);
    }

    @GetMapping("/verify-request")
    public R<?> myVerifyRequests(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        return authService.myVerifyRequests(userId);
    }
}
