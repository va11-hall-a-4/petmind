package com.petmind.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("post_likes")
public class PostLike extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;

    private Long userId;
}
