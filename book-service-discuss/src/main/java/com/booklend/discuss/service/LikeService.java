package com.booklend.discuss.service;

public interface LikeService {

    /**
     * 点赞/取消点赞
     * @return true-已点赞, false-已取消
     */
    boolean toggle(Long commentId, Long userId);

    /**
     * 检查是否已点赞
     */
    boolean check(Long commentId, Long userId);
}
