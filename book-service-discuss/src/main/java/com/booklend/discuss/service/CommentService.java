package com.booklend.discuss.service;

import com.booklend.common.entity.DiscussComment;

import java.util.List;

public interface CommentService {

    List<DiscussComment> listByTopicId(Long topicId, Long userId);

    /**
     * 发表评论
     */
    DiscussComment add(DiscussComment comment);

    /**
     * 删除评论（校验是否为自己的评论）
     */
    void delete(Long id, Long userId);
}
