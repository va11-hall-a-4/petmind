package com.petmind.controller;

import com.petmind.common.Result;
import com.petmind.entity.User;
import com.petmind.entity.ChatMessage;
import com.petmind.entity.ChatSession;
import com.petmind.mapper.UserMapper;
import com.petmind.service.ChatService;
import com.petmind.service.ChatSessionService;
import com.petmind.vo.MedicalReply;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final ChatSessionService sessionService;
    private final UserMapper userMapper;

    @PostMapping("/send")
    public Result<MedicalReply> sendMessage(@RequestBody Map<String, Object> params) {
        String content = (String) params.get("content");
        String mode = (String) params.get("mode");
        Long sessionId = params.get("sessionId") != null ? Long.valueOf(params.get("sessionId").toString()) : null;

        if (content == null || content.trim().isEmpty()) {
            return Result.error("内容不能为空");
        }

        Long userId;
        try {
            userId = getCurrentUserId();
        } catch (IllegalStateException e) {
            return Result.error(401, e.getMessage());
        }

        try {
            MedicalReply response = chatService.processChat(content, mode, sessionId, userId);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    @GetMapping("/sessions")
    public Result<List<ChatSession>> getSessions() {
        Long userId;
        try {
            userId = getCurrentUserId();
        } catch (IllegalStateException e) {
            return Result.error(401, e.getMessage());
        }
        return Result.success(sessionService.getUserSessions(userId)); 
    }

    @GetMapping("/sessions/{id}")
    public Result<List<ChatMessage>> getSessionMessages(@PathVariable Long id) {
        Long userId;
        try {
            userId = getCurrentUserId();
        } catch (IllegalStateException e) {
            return Result.error(401, e.getMessage());
        }

        try {
            return Result.success(sessionService.getSessionMessages(id, userId, 50));
        } catch (IllegalArgumentException e) {
            return Result.error(404, e.getMessage());
        } catch (Exception e) {
            return Result.error("加载失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/sessions/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        Long userId;
        try {
            userId = getCurrentUserId();
        } catch (IllegalStateException e) {
            return Result.error(401, e.getMessage());
        }

        try {
            sessionService.deleteSession(id, userId);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.error(404, e.getMessage());
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("用户未登录");
        }

        String username = authentication.getName();
        if (username == null || username.isBlank() || "anonymousUser".equals(username)) {
            throw new IllegalStateException("用户未登录");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, username).or().eq(User::getEmail, username);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new IllegalStateException("用户不存在");
        }

        return user.getId();
    }
}
