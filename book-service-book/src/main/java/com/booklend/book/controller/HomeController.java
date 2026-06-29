package com.booklend.book.controller;

import com.booklend.book.service.HomeService;
import com.booklend.common.entity.Banner;
import com.booklend.common.entity.BorrowRules;
import com.booklend.common.entity.Gonggao;
import com.booklend.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/book")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    /* ========== Banner 轮播图 ========== */

    @GetMapping("/banner")
    public R<List<Banner>> bannerList() {
        return R.ok(homeService.bannerList());
    }

    @PostMapping("/banner")
    public R<Object> bannerAdd(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                                @RequestBody Banner banner) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        homeService.bannerAdd(banner);
        return R.ok("添加成功");
    }

    @DeleteMapping("/banner/{id}")
    public R<Object> bannerDelete(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                                   @PathVariable Long id) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        homeService.bannerDelete(id);
        return R.ok("删除成功");
    }

    /* ========== Gonggao 公告 ========== */

    @GetMapping("/announcement")
    public R<List<Gonggao>> gonggaoList() {
        return R.ok(homeService.gonggaoList());
    }

    @PostMapping("/announcement")
    public R<Object> gonggaoAdd(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                                 @RequestBody Gonggao gonggao) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        homeService.gonggaoAdd(gonggao);
        return R.ok("添加成功");
    }

    @PutMapping("/announcement")
    public R<Object> gonggaoUpdate(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                                    @RequestBody Gonggao gonggao) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        homeService.gonggaoUpdate(gonggao);
        return R.ok("修改成功");
    }

    @DeleteMapping("/announcement/{id}")
    public R<Object> gonggaoDelete(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                                    @PathVariable Long id) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        homeService.gonggaoDelete(id);
        return R.ok("删除成功");
    }

    /* ========== BorrowRules 借阅须知 ========== */

    @GetMapping("/rules")
    public R<List<BorrowRules>> rulesList() {
        return R.ok(homeService.rulesList());
    }

    @PostMapping("/rules")
    public R<Object> rulesAdd(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                               @RequestBody BorrowRules rules) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        homeService.rulesAdd(rules);
        return R.ok("添加成功");
    }

    @PutMapping("/rules")
    public R<Object> rulesUpdate(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                                  @RequestBody BorrowRules rules) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        homeService.rulesUpdate(rules);
        return R.ok("修改成功");
    }

    @DeleteMapping("/rules/{id}")
    public R<Object> rulesDelete(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                                  @PathVariable Long id) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        homeService.rulesDelete(id);
        return R.ok("删除成功");
    }
}
