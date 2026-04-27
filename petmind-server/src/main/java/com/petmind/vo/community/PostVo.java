package com.petmind.vo.community;

import com.petmind.vo.auth.UserVo;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostVo {
    private Long id;
    private String title;
    private String content;
    private List<String> images;
    private String tag;
    private Integer viewCount;
    private Boolean isFromChat;
    private Integer likeCount;
    private Integer commentCount;
    private Integer shareCount;
    private Boolean likedByCurrentUser;
    private LocalDateTime createTime;
    private UserVo user;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public Boolean getIsFromChat() { return isFromChat; }
    public void setIsFromChat(Boolean isFromChat) { this.isFromChat = isFromChat; }
    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }
    public Integer getShareCount() { return shareCount; }
    public void setShareCount(Integer shareCount) { this.shareCount = shareCount; }
    public Boolean getLikedByCurrentUser() { return likedByCurrentUser; }
    public void setLikedByCurrentUser(Boolean likedByCurrentUser) { this.likedByCurrentUser = likedByCurrentUser; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public UserVo getUser() { return user; }
    public void setUser(UserVo user) { this.user = user; }
}
