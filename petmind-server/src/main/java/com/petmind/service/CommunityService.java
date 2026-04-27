package com.petmind.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmind.entity.Comment;
import com.petmind.entity.Post;
import com.petmind.entity.PostLike;
import com.petmind.entity.User;
import com.petmind.mapper.CommentMapper;
import com.petmind.mapper.PostLikeMapper;
import com.petmind.mapper.PostMapper;
import com.petmind.mapper.UserMapper;
import com.petmind.vo.auth.UserVo;
import com.petmind.vo.community.CommentVo;
import com.petmind.vo.community.PostVo;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CommunityService {

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final OssService ossService;
    private final CommentMapper commentMapper;
    private final PostLikeMapper postLikeMapper;

    public CommunityService(
            PostMapper postMapper,
            UserMapper userMapper,
            OssService ossService,
            CommentMapper commentMapper,
            PostLikeMapper postLikeMapper
    ) {
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.ossService = ossService;
        this.commentMapper = commentMapper;
        this.postLikeMapper = postLikeMapper;
    }

    public List<PostVo> getPosts(String tag, String keyword, String filter) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(tag) && !"all".equals(tag)) {
            wrapper.eq(Post::getTag, tag);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(q -> q.like(Post::getTitle, keyword).or().like(Post::getContent, keyword));
        }
        wrapper.orderByDesc(Post::getCreateTime);

        User currentUser = getCurrentUserEntityNullable();
        if (StringUtils.hasText(filter) && !"all".equals(filter)) {
            if (currentUser == null) {
                throw new RuntimeException("请先登录后使用互动筛选");
            }
            if ("liked".equals(filter)) {
                List<PostLike> likes = postLikeMapper.selectList(new LambdaQueryWrapper<PostLike>()
                        .eq(PostLike::getUserId, currentUser.getId()));
                List<Long> postIds = likes.stream().map(PostLike::getPostId).distinct().toList();
                if (postIds.isEmpty()) {
                    return List.of();
                }
                wrapper.in(Post::getId, postIds);
            } else if ("commented".equals(filter)) {
                List<Comment> commentList = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getUserId, currentUser.getId())
                        .eq(Comment::getIsDeleted, false));
                List<Long> postIds = commentList.stream().map(Comment::getPostId).distinct().toList();
                if (postIds.isEmpty()) {
                    return List.of();
                }
                wrapper.in(Post::getId, postIds);
            }
        }

        List<Post> posts = postMapper.selectList(wrapper);
        return posts.stream().map(post -> convertToVo(post, currentUser)).collect(Collectors.toList());
    }

    public PostVo createPost(Post post) {
        User user = getCurrentUserEntity();

        post.setUserId(user.getId());
        post.setImages(ossService.normalizeStoredUrls(post.getImages()));
        if (post.getCreateTime() == null) {
            post.setCreateTime(LocalDateTime.now());
        }
        if (post.getUpdateTime() == null) {
            post.setUpdateTime(LocalDateTime.now());
        }
        post.setViewCount(0);
        post.setShareCount(0);
        if (post.getIsFromChat() == null) {
            post.setIsFromChat(false);
        }
        postMapper.insert(post);

        return convertToVo(post, user);
    }

    public List<PostVo> getMyPosts() {
        User user = getCurrentUserEntity();

        List<Post> posts = postMapper.selectList(new LambdaQueryWrapper<Post>()
                .eq(Post::getUserId, user.getId())
                .orderByDesc(Post::getCreateTime));

        return posts.stream().map(post -> convertToVo(post, user)).collect(Collectors.toList());
    }

    public void deletePost(Long postId) {
        User user = getCurrentUserEntity();

        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        if (!user.getId().equals(post.getUserId())) {
            throw new RuntimeException("无权删除该帖子");
        }

        postMapper.deleteById(postId);
    }

    public PostVo getPostDetail(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        post.setViewCount((post.getViewCount() == null ? 0 : post.getViewCount()) + 1);
        postMapper.updateById(post);

        return convertToVo(post, getCurrentUserEntityNullable());
    }

    public PostVo toggleLike(Long postId) {
        User user = getCurrentUserEntity();
        Post post = requirePost(postId);

        PostLike existingLike = postLikeMapper.selectOne(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getPostId, postId)
                .eq(PostLike::getUserId, user.getId())
                .last("LIMIT 1"));

        if (existingLike == null) {
            PostLike postLike = new PostLike();
            postLike.setPostId(postId);
            postLike.setUserId(user.getId());
            postLikeMapper.insert(postLike);
        } else {
            postLikeMapper.deleteById(existingLike.getId());
        }

        return convertToVo(post, user);
    }

    public PostVo recordShare(Long postId) {
        Post post = requirePost(postId);
        post.setShareCount((post.getShareCount() == null ? 0 : post.getShareCount()) + 1);
        postMapper.updateById(post);
        return convertToVo(post, getCurrentUserEntityNullable());
    }

    public List<CommentVo> getComments(Long postId) {
        requirePost(postId);

        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .orderByAsc(Comment::getCreateTime));

        return buildCommentTree(comments);
    }

    public CommentVo createComment(Long postId, String content, Long parentId) {
        User user = getCurrentUserEntity();
        requirePost(postId);

        if (!StringUtils.hasText(content)) {
            throw new RuntimeException("评论内容不能为空");
        }

        if (parentId != null) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent == null || !Objects.equals(parent.getPostId(), postId)) {
                throw new RuntimeException("父评论不存在");
            }
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(user.getId());
        comment.setParentId(parentId);
        comment.setContent(content.trim());
        comment.setIsDeleted(false);
        commentMapper.insert(comment);

        Comment saved = commentMapper.selectById(comment.getId());
        return convertCommentToVo(saved);
    }


    public void deleteComment(Long postId, Long commentId) {
        User user = getCurrentUserEntity();
        requirePost(postId);

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || !Objects.equals(comment.getPostId(), postId) || Boolean.TRUE.equals(comment.getIsDeleted())) {
            throw new RuntimeException("评论不存在");
        }

        if (!Objects.equals(comment.getUserId(), user.getId())) {
            throw new RuntimeException("无权删除该评论");
        }

        comment.setIsDeleted(true);
        comment.setContent("该评论已删除");
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.updateById(comment);
    }

    private Post requirePost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        return post;
    }

    private PostVo convertToVo(Post post, User currentUser) {
        PostVo vo = new PostVo();
        BeanUtils.copyProperties(post, vo);
        vo.setImages(ossService.resolveAccessibleUrls(post.getImages()));
        vo.setLikeCount(Math.toIntExact(postLikeMapper.selectCount(new LambdaQueryWrapper<PostLike>().eq(PostLike::getPostId, post.getId()))));
        vo.setCommentCount(Math.toIntExact(commentMapper.selectCount(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, post.getId())
                .eq(Comment::getIsDeleted, false))));
        vo.setShareCount(post.getShareCount() == null ? 0 : post.getShareCount());
        vo.setLikedByCurrentUser(currentUser != null && postLikeMapper.selectCount(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getPostId, post.getId())
                .eq(PostLike::getUserId, currentUser.getId())) > 0);

        User user = userMapper.selectById(post.getUserId());
        if (user != null) {
            UserVo userVo = new UserVo();
            BeanUtils.copyProperties(user, userVo);
            userVo.setAvatarUrl(ossService.resolveAccessibleUrl(userVo.getAvatarUrl()));
            vo.setUser(userVo);
        }

        return vo;
    }

    private List<CommentVo> buildCommentTree(List<Comment> comments) {
        if (comments.isEmpty()) {
            return List.of();
        }

        Map<Long, CommentVo> commentMap = new LinkedHashMap<>();
        for (Comment comment : comments) {
            if (Boolean.TRUE.equals(comment.getIsDeleted())) {
                continue;
            }
            CommentVo vo = convertCommentToVo(comment);
            vo.setReplies(new ArrayList<>());
            commentMap.put(comment.getId(), vo);
        }

        List<CommentVo> roots = new ArrayList<>();
        for (Comment comment : comments) {
            CommentVo current = commentMap.get(comment.getId());
            if (current == null) {
                continue;
            }
            if (comment.getParentId() == null) {
                roots.add(current);
            } else {
                CommentVo parent = commentMap.get(comment.getParentId());
                if (parent != null) {
                    parent.getReplies().add(current);
                } else {
                    roots.add(current);
                }
            }
        }

        roots.sort(Comparator.comparing(CommentVo::getCreateTime));
        for (CommentVo root : roots) {
            root.getReplies().sort(Comparator.comparing(CommentVo::getCreateTime));
        }
        return roots;
    }

    private CommentVo convertCommentToVo(Comment comment) {
        CommentVo vo = new CommentVo();
        BeanUtils.copyProperties(comment, vo);

        if (comment.getParentId() != null) {
            Comment parent = commentMapper.selectById(comment.getParentId());
            if (parent != null) {
                User parentUser = userMapper.selectById(parent.getUserId());
                if (parentUser != null) {
                    vo.setReplyToNickname(parentUser.getNickname());
                }
            }
        }

        User user = userMapper.selectById(comment.getUserId());
        if (user != null) {
            UserVo userVo = new UserVo();
            BeanUtils.copyProperties(user, userVo);
            userVo.setAvatarUrl(ossService.resolveAccessibleUrl(userVo.getAvatarUrl()));
            vo.setUser(userVo);
        }
        if (vo.getReplies() == null) {
            vo.setReplies(new ArrayList<>());
        }
        return vo;
    }

    private User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("用户未登录");
        }

        String username = authentication.getName();
        if (username == null || username.isBlank() || "anonymousUser".equals(username)) {
            throw new RuntimeException("用户未登录");
        }

        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getPhone, username).or().eq(User::getEmail, username);
        User user = userMapper.selectOne(userWrapper);

        if (user == null) {
            throw new RuntimeException("用户未登录");
        }

        return user;
    }

    private User getCurrentUserEntityNullable() {
        try {
            return getCurrentUserEntity();
        } catch (Exception ignored) {
            return null;
        }
    }
}
