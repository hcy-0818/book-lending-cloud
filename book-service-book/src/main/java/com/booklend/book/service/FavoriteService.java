package com.booklend.book.service;

import com.booklend.common.entity.Favorite;
import java.util.List;

public interface FavoriteService {

    /**
     * 收藏/取消收藏，返回true表示已收藏，false表示已取消
     */
    boolean toggle(Long userId, Long bookId);

    /**
     * 获取用户收藏列表，关联book表
     */
    List<Favorite> myList(Long userId);

    /**
     * 检查是否已收藏
     */
    boolean check(Long userId, Long bookId);

    /**
     * 我的收藏列表（含书籍信息）
     */
    java.util.List<java.util.Map<String, Object>> myListWithBook(Long userId);
}
