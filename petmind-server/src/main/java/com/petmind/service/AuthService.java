package com.petmind.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmind.dto.auth.ForgotPasswordDto;
import com.petmind.dto.auth.LoginDto;
import com.petmind.dto.auth.RegisterDto;
import com.petmind.dto.auth.UpdateProfileDto;
import com.petmind.entity.User;
import com.petmind.mapper.UserMapper;
import com.petmind.security.JwtUtils;
import com.petmind.vo.auth.UserVo;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final OssService ossService;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthService(
        UserMapper userMapper,
        PasswordEncoder passwordEncoder,
        JwtUtils jwtUtils,
        AuthenticationManager authenticationManager,
        OssService ossService,
        TokenBlacklistService tokenBlacklistService
    ) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.authenticationManager = authenticationManager;
        this.ossService = ossService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    public UserVo register(RegisterDto registerDto) {
        // 检查手机号是否已注册
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, registerDto.getPhone().trim());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new IllegalArgumentException("手机号已注册");
        }

        User user = new User();
        user.setPhone(registerDto.getPhone().trim());
        user.setEmail(registerDto.getEmail() == null ? null : registerDto.getEmail().trim());
        user.setNickname(registerDto.getNickname().trim());
        user.setPasswordHash(passwordEncoder.encode(registerDto.getPassword()));

        userMapper.insert(user);

        return toUserVo(user);
    }

    public String login(LoginDto loginDto) {
        String username = loginDto.getPhone().trim();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, loginDto.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = findUserByUsername(username);
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);
        return jwtUtils.generateToken(userDetails);
    }

    public void forgotPassword(ForgotPasswordDto forgotPasswordDto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, forgotPasswordDto.getPhone().trim())
                .last("LIMIT 1"));

        if (user == null) {
            throw new IllegalArgumentException("该手机号尚未注册");
        }

        String nickname = forgotPasswordDto.getNickname().trim();
        if (user.getNickname() == null || !user.getNickname().trim().equals(nickname)) {
            throw new IllegalArgumentException("手机号与昵称不匹配");
        }

        user.setPasswordHash(passwordEncoder.encode(forgotPasswordDto.getNewPassword()));
        userMapper.updateById(user);
    }

    public void logout(String authorizationHeader) {
        String token = extractBearerToken(authorizationHeader);
        long ttlMillis;
        try {
            ttlMillis = jwtUtils.getRemainingExpirationMillis(token);
        } catch (Exception e) {
            throw new IllegalArgumentException("登录凭证无效");
        }
        tokenBlacklistService.blacklistToken(token, ttlMillis);
    }

    public UserVo getCurrentUser() {
        User user = getCurrentUserEntity();
        return toUserVo(user);
    }

    public UserVo updateCurrentUser(UpdateProfileDto updateProfileDto) {
        User user = getCurrentUserEntity();

        user.setNickname(updateProfileDto.getNickname().trim());
        user.setAvatarUrl(ossService.normalizeStoredUrl(updateProfileDto.getAvatarUrl()));
        user.setBio(updateProfileDto.getBio());
        user.setLocation(updateProfileDto.getLocation());
        user.setPetYears(updateProfileDto.getPetYears() == null ? 0 : updateProfileDto.getPetYears());
        userMapper.updateById(user);

        return toUserVo(user);
    }

    private UserVo toUserVo(User user) {
        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(user, userVo);
        userVo.setAvatarUrl(ossService.resolveAccessibleUrl(userVo.getAvatarUrl()));
        return userVo;
    }

    private User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("未登录");
        }

        String username = authentication.getName();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, username).or().eq(User::getEmail, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        return user;
    }

    private User findUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, username).or().eq(User::getEmail, username);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user;
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank() || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalStateException("缺少登录凭证");
        }
        return authorizationHeader.substring(7).trim();
    }
}
