package com.booklend.book.service;

import com.booklend.common.entity.Pinglun;
import java.util.List;

public interface CommentService {

    /**
     * 获取书籍评论列表，按创建时间倒序
     */
    List<Pinglun> listByBookId(Long bookId);

    /**
     * 发表评论
     */
    boolean add(Pinglun pinglun);

    /**
     * 删除评论（只能删除自己的）
     */
    boolean delete(Long id, Long userId);
}
