package com.booklend.book.controller;

import com.booklend.book.service.FavoriteService;
import com.booklend.common.entity.Favorite;
import com.booklend.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/book/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{bookId}")
    public R<Object> toggle(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                             @PathVariable Long bookId) {
        if (userId == null) return R.unauthorized("请先登录");
        boolean favorited = favoriteService.toggle(userId, bookId);
        return R.ok(favorited ? "已收藏" : "已取消收藏");
    }

    @GetMapping("/list")
    public R<List<Map<String, Object>>> myList(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) return R.unauthorized("请先登录");
        return R.ok(favoriteService.myListWithBook(userId));
    }

    @GetMapping("/check/{bookId}")
    public R<Boolean> check(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                             @PathVariable Long bookId) {
        if (userId == null) return R.unauthorized("请先登录");
        return R.ok(favoriteService.check(userId, bookId));
    }
}
