package com.booklend.book.controller;

import com.booklend.book.service.CommentService;
import com.booklend.common.entity.Pinglun;
import com.booklend.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/book/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 获取书籍评论列表
     */
    @GetMapping("/list/{bookId}")
    public R<List<Pinglun>> listByBookId(@PathVariable Long bookId) {
        return R.ok(commentService.listByBookId(bookId));
    }

    /**
     * 发表评论（需登录）
     */
    @PostMapping
    public R<Object> add(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                          @RequestBody Pinglun pinglun) {
        if (userId == null) {
            return R.unauthorized("请先登录");
        }
        pinglun.setUserId(userId);
        commentService.add(pinglun);
        return R.ok("评论成功");
    }

    /**
     * 删除评论（只能删除自己的）
     */
    @DeleteMapping("/{id}")
    public R<Object> delete(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                             @PathVariable Long id) {
        if (userId == null) {
            return R.unauthorized("请先登录");
        }
        try {
            commentService.delete(id, userId);
            return R.ok("删除成功");
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }
}
