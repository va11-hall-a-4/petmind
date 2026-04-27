package com.petmind.controller;

import com.petmind.common.Result;
import com.petmind.dto.auth.ForgotPasswordDto;
import com.petmind.dto.auth.LoginDto;
import com.petmind.dto.auth.RegisterDto;
import com.petmind.dto.auth.UpdateProfileDto;
import com.petmind.service.AuthService;
import com.petmind.vo.auth.UserVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<UserVo> register(@Valid @RequestBody RegisterDto registerDto) {
        UserVo userVo = authService.register(registerDto);
        return Result.success(userVo);
    }

    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginDto loginDto) {
        String token = authService.login(loginDto);
        return Result.success(token);
    }

    @PostMapping("/forgot-password")
    public Result<Void> forgotPassword(@Valid @RequestBody ForgotPasswordDto forgotPasswordDto) {
        authService.forgotPassword(forgotPasswordDto);
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        authService.logout(authorizationHeader);
        return Result.success();
    }

    @GetMapping("/profile")
    public Result<UserVo> getProfile() {
        UserVo userVo = authService.getCurrentUser();
        return Result.success(userVo);
    }

    @PutMapping("/profile")
    public Result<UserVo> updateProfile(@Valid @RequestBody UpdateProfileDto updateProfileDto) {
        UserVo userVo = authService.updateCurrentUser(updateProfileDto);
        return Result.success(userVo);
    }
}
