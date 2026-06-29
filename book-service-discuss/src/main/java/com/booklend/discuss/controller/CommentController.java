package com.booklend.discuss.controller;

import com.booklend.common.entity.DiscussComment;
import com.booklend.common.result.R;
import com.booklend.discuss.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/discuss/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 获取主题下的评论列表
     */
    @GetMapping("/list/{topicId}")
    public R<List<DiscussComment>> listByTopicId(@PathVariable Long topicId,
                                                  @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        List<DiscussComment> list = commentService.listByTopicId(topicId, userId);
        return R.ok(list);
    }

    /**
     * 发表评论（需登录，userId从Header X-User-Id获取）
     */
    @PostMapping
    public R<DiscussComment> add(@RequestBody Map<String, Object> params,
                                  @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) {
            return R.unauthorized("请先登录");
        }
        Long topicId = params.get("topicId") != null ? Long.valueOf(params.get("topicId").toString()) : null;
        String content = params.get("content") != null ? params.get("content").toString() : null;
        if (topicId == null || content == null) {
            return R.fail("topicId和content不能为空");
        }
        DiscussComment comment = new DiscussComment();
        comment.setUserId(userId);
        comment.setTopicId(topicId);
        comment.setContent(content);
        DiscussComment result = commentService.add(comment);
        return R.ok(result);
    }

    /**
     * 删除自己的评论（需登录，校验是否为本人）
     */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id,
                           @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) {
            return R.unauthorized("请先登录");
        }
        commentService.delete(id, userId);
        return R.ok();
    }
}
