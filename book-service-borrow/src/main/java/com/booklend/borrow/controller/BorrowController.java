package com.booklend.borrow.controller;

import com.booklend.borrow.dto.BorrowHistoryDTO;
import com.booklend.borrow.service.BorrowService;
import com.booklend.common.result.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    /**
     * 借书
     */
    @PostMapping("/borrow/{bookId}")
    public R<Void> borrow(@RequestHeader("X-User-Id") Long userId,
                          @PathVariable Long bookId) {
        log.info("借书请求: userId={}, bookId={}", userId, bookId);
        borrowService.borrow(userId, bookId);
        return R.ok("借阅成功", null);
    }

    /**
     * 还书
     */
    @PostMapping("/return/{borrowId}")
    public R<Void> returnBook(@RequestHeader("X-User-Id") Long userId,
                              @PathVariable Long borrowId) {
        log.info("还书请求: userId={}, borrowId={}", userId, borrowId);
        borrowService.returnBook(userId, borrowId);
        return R.ok("归还成功", null);
    }

    /**
     * 借阅历史（用户看自己的，管理员看全部）
     */
    @GetMapping("/history")
    public R<List<BorrowHistoryDTO>> history(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        List<BorrowHistoryDTO> list = userId != null ? borrowService.history(userId) : borrowService.allHistory();
        return R.ok(list);
    }

    /**
     * 当前借阅中（用户看自己的，管理员看全部）
     */
    @GetMapping("/current")
    public R<List<BorrowHistoryDTO>> current(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        List<BorrowHistoryDTO> list = userId != null ? borrowService.current(userId) : borrowService.allCurrent();
        return R.ok(list);
    }

    /**
     * 超期未还列表（管理员）
     */
    @GetMapping("/overdue")
    public R<List<BorrowHistoryDTO>> overdue(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId) {
        if (adminId == null) return R.unauthorized("请先登录管理员账号");
        return R.ok(borrowService.overdue());
    }
}
