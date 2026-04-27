package com.petmind.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmind.entity.ChatMessage;
import com.petmind.entity.ChatSession;
import com.petmind.mapper.ChatMessageMapper;
import com.petmind.mapper.ChatSessionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionService {

    private final ChatSessionMapper sessionMapper;
    private final ChatMessageMapper messageMapper;

    /**
     * 获取或创建会话
     */
    @Transactional
    public ChatSession getOrCreateSession(Long sessionId, Long userId, String mode) {
        if (sessionId != null) {
            ChatSession session = sessionMapper.selectById(sessionId);
            if (session != null && session.getUserId().equals(userId)) {
                return session;
            }
        }
        
        ChatSession session = ChatSession.builder()
                .userId(userId)
                .mode(mode)
                .title("新会话")
                .messageCount(0)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        
        sessionMapper.insert(session);
        return session;
    }

    /**
     * 获取最近消息
     */
    public List<ChatMessage> getRecentMessages(Long sessionId, Long userId, int limit) {
        return messageMapper.selectList(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .eq(ChatMessage::getUserId, userId)
                .orderByAsc(ChatMessage::getCreateTime)
                .last("LIMIT " + limit));
    }

    public List<ChatMessage> getSessionMessages(Long sessionId, Long userId, int limit) {
        ChatSession session = getOwnedSession(sessionId, userId);
        return getRecentMessages(session.getId(), userId, limit);
    }

    /**
     * 保存消息
     */
    @Transactional
    public void saveMessage(Long sessionId, Long userId, String role, String content, Map<String, Object> meta) {
        ChatMessage message = ChatMessage.builder()
                .sessionId(sessionId)
                .userId(userId)
                .role(role)
                .content(content)
                .medicalMeta(meta)
                .isConvertedToPost(false)
                .createTime(LocalDateTime.now())
                .build();
        
        messageMapper.insert(message);
        
        // 更新会话状态
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session != null) {
            int currentCount = session.getMessageCount() == null ? 0 : session.getMessageCount();
            session.setMessageCount(currentCount + 1);
            session.setLastMessageAt(LocalDateTime.now());
            session.setUpdateTime(LocalDateTime.now());
            // 如果是第一条用户消息，更新标题
            if (currentCount == 0 && "user".equals(role)) {
                String title = content.length() > 20 ? content.substring(0, 17) + "..." : content;
                session.setTitle(title);
            }
            sessionMapper.updateById(session);
        }
    }

    /**
     * 获取用户的会话列表
     */
    public List<ChatSession> getUserSessions(Long userId) {
        return sessionMapper.selectList(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getUserId, userId)
                .orderByDesc(ChatSession::getUpdateTime));
    }

    @Transactional
    public void deleteSession(Long sessionId, Long userId) {
        ChatSession session = getOwnedSession(sessionId, userId);
        sessionMapper.deleteById(session.getId());
    }

    private ChatSession getOwnedSession(Long sessionId, Long userId) {
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new IllegalArgumentException("会话不存在");
        }
        return session;
    }

    /**
     * 获取会话详情
     */
    public ChatSession getSession(Long sessionId) {
        return sessionMapper.selectById(sessionId);
    }
}
