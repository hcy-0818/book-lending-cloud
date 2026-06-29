package com.booklend.book.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booklend.common.entity.Book;

public interface BookService {

    /**
     * 分页查询书籍列表，支持keyword模糊匹配(name或author)和category筛选
     */
    Page<Book> list(Integer page, Integer size, String keyword, String category);

    /**
     * 根据id查询书籍详情
     */
    Book detail(Long id);

    /**
     * 添加书籍
     */
    boolean add(Book book);

    /**
     * 修改书籍
     */
    boolean update(Book book);

    /**
     * 逻辑删除书籍
     */
    boolean delete(Long id);
}
