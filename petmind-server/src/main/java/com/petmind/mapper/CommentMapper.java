package com.petmind.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petmind.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
