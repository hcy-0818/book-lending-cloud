package com.booklend.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.booklend.book.mapper.BookMapper;
import com.booklend.book.service.BookService;
import com.booklend.common.entity.Book;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    @Override
    public Page<Book> list(Integer page, Integer size, String keyword, String category) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Book::getName, keyword).or().like(Book::getAuthor, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Book::getCategory, category);
        }
        wrapper.orderByDesc(Book::getCreateTime);
        return page(Page.of(page, size), wrapper);
    }

    @Override
    public Book detail(Long id) {
        return getById(id);
    }

    @Override
    public boolean add(Book book) {
        return save(book);
    }

    @Override
    public boolean update(Book book) {
        return updateById(book);
    }

    @Override
    public boolean delete(Long id) {
        return removeById(id);
    }
}
