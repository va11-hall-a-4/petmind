package com.petmind.controller;

import com.petmind.common.Result;
import com.petmind.dto.community.CreateCommentDto;
import com.petmind.entity.Post;
import com.petmind.service.CommunityService;
import com.petmind.vo.community.CommentVo;
import com.petmind.vo.community.PostVo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    @GetMapping
    public Result<List<PostVo>> getPosts(
            @RequestParam(required = false) String tag,
            @RequestParam(required = false, name = "q") String keyword,
            @RequestParam(required = false) String filter
    ) {
        return Result.success(communityService.getPosts(tag, keyword, filter));
    }

    @GetMapping("/mine")
    public Result<List<PostVo>> getMyPosts() {
        try {
            return Result.success(communityService.getMyPosts());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<PostVo> createPost(@RequestBody Post post) {
        try {
            return Result.success(communityService.createPost(post));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/like")
    public Result<PostVo> toggleLike(@PathVariable Long id) {
        try {
            return Result.success(communityService.toggleLike(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/share")
    public Result<PostVo> sharePost(@PathVariable Long id) {
        try {
            return Result.success(communityService.recordShare(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/comments")
    public Result<List<CommentVo>> getComments(@PathVariable Long id) {
        try {
            return Result.success(communityService.getComments(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/comments")
    public Result<CommentVo> createComment(@PathVariable Long id, @RequestBody CreateCommentDto dto) {
        try {
            return Result.success(communityService.createComment(id, dto.getContent(), dto.getParentId()));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{postId}/comments/{commentId}")
    public Result<Void> deleteComment(@PathVariable Long postId, @PathVariable Long commentId) {
        try {
            communityService.deleteComment(postId, commentId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        try {
            communityService.deletePost(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<PostVo> getPostDetail(@PathVariable Long id) {
        try {
            return Result.success(communityService.getPostDetail(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
