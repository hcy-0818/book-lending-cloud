package com.booklend.discuss.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booklend.common.entity.DiscussTopic;

import java.util.Map;

public interface TopicService {

    /**
     * 分页查询讨论主题列表，支持按分类筛选
     */
    Page<DiscussTopic> list(Integer page, Integer size, String category);

    /**
     * 主题详情（含评论列表）
     */
    Map<String, Object> detail(Long id);

    /**
     * 创建主题
     */
    DiscussTopic create(DiscussTopic topic);

    /**
     * 修改主题
     */
    DiscussTopic update(DiscussTopic topic);

    /**
     * 删除主题
     */
    void delete(Long id);
}
