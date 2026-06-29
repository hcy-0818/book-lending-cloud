package com.booklend.discuss.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booklend.common.entity.DiscussTopic;
import com.booklend.common.result.R;
import com.booklend.discuss.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/discuss/topic")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    /**
     * 讨论主题列表（分页，支持?category=兴趣小组/学术探讨/寻章摘句 筛选）
     */
    @GetMapping("/list")
    public R<Page<DiscussTopic>> list(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) String category) {
        Page<DiscussTopic> result = topicService.list(page, size, category);
        return R.ok(result);
    }

    /**
     * 主题详情（含评论列表）
     */
    @GetMapping("/detail/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        Map<String, Object> result = topicService.detail(id);
        if (result == null) {
            return R.fail("主题不存在");
        }
        return R.ok(result);
    }

    /**
     * 创建主题（管理员）
     */
    @PostMapping
    public R<DiscussTopic> create(@RequestBody DiscussTopic topic,
                                   @RequestHeader(value = "X-Admin-Id", required = false) Long adminId) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        DiscussTopic result = topicService.create(topic);
        return R.ok(result);
    }

    /**
     * 修改主题（管理员）
     */
    @PutMapping
    public R<DiscussTopic> update(@RequestBody DiscussTopic topic,
                                   @RequestHeader(value = "X-Admin-Id", required = false) Long adminId) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        DiscussTopic result = topicService.update(topic);
        return R.ok(result);
    }

    /**
     * 删除主题（管理员）
     */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id,
                           @RequestHeader(value = "X-Admin-Id", required = false) Long adminId) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        topicService.delete(id);
        return R.ok();
    }
}
