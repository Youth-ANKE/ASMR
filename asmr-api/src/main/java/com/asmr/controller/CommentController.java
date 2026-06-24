package com.asmr.controller;

import com.asmr.common.Result;
import com.asmr.entity.Comment;
import com.asmr.mapper.CommentMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论控制器
 *
 * @author asmr-team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/comments")
@RequiredArgsConstructor
@Api(tags = "评论管理")
public class CommentController {

    private final CommentMapper commentMapper;

    /**
     * 获取视频评论列表
     *
     * @param videoId 视频ID
     * @return 评论列表
     */
    @GetMapping("/{videoId}")
    @ApiOperation("获取视频评论")
    public Result<List<Comment>> getComments(
            @ApiParam("视频ID") @PathVariable Long videoId) {
        List<Comment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getVideoId, videoId)
                        .eq(Comment::getParentId, 0)
                        .orderByDesc(Comment::getCreatedAt));
        return Result.ok(comments);
    }

    /**
     * 发表评论
     *
     * @param comment 评论信息(videoId, content, parentId)
     * @param request HTTP请求
     * @return 评论结果
     */
    @PostMapping
    @ApiOperation("发表评论")
    public Result<Comment> addComment(
            @RequestBody Comment comment,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        comment.setUserId(userId);
        comment.setLikeCount(0);
        comment.setCreatedAt(LocalDateTime.now());
        // 如果没有指定父评论, 则为一级评论
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        // 如果是一级评论, rootId 等于自身ID(插入后设置)
        if (comment.getRootId() == null) {
            comment.setRootId(0L);
        }
        commentMapper.insert(comment);
        // 如果是一级评论, 更新 rootId 为自身ID
        if (comment.getParentId() == 0L) {
            comment.setRootId(comment.getId());
            commentMapper.updateById(comment);
        }
        log.info("评论发表成功: videoId={}, userId={}", comment.getVideoId(), userId);
        return Result.ok(comment);
    }
}
