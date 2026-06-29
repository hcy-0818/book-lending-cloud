package com.booklend.discuss.controller;

import com.booklend.common.result.R;
import com.booklend.discuss.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/discuss/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    /**
     * 点赞/取消点赞（需登录）
     */
    @PostMapping("/{commentId}")
    public R<Boolean> toggle(@PathVariable Long commentId,
                              @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) return R.unauthorized("请先登录");
        return R.ok(likeService.toggle(commentId, userId));
    }

    @GetMapping("/check/{commentId}")
    public R<Boolean> check(@PathVariable Long commentId,
                             @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) return R.unauthorized("请先登录");
        return R.ok(likeService.check(commentId, userId));
    }
}
