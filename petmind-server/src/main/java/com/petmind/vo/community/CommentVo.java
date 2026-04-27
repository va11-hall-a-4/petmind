package com.petmind.vo.community;

import com.petmind.vo.auth.UserVo;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class CommentVo {
    private Long id;
    private Long postId;
    private Long parentId;
    private String content;
    private String replyToNickname;
    private LocalDateTime createTime;
    private UserVo user;
    private List<CommentVo> replies = new ArrayList<>();
}
