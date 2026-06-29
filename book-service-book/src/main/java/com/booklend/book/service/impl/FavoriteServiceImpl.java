package com.booklend.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.booklend.book.mapper.BookMapper;
import com.booklend.book.mapper.FavoriteMapper;
import com.booklend.book.service.FavoriteService;
import com.booklend.common.entity.Book;
import com.booklend.common.entity.Favorite;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private final BookMapper bookMapper;

    @Override
    public boolean toggle(Long userId, Long bookId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getBookId, bookId);
        Favorite exist = getOne(wrapper);
        if (exist != null) {
            removeById(exist.getId());
            return false;
        } else {
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setBookId(bookId);
            save(favorite);
            return true;
        }
    }

    @Override
    public List<Favorite> myList(Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreateTime);
        return list(wrapper);
    }

    @Override
    public boolean check(Long userId, Long bookId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getBookId, bookId);
        return count(wrapper) > 0;
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> myListWithBook(Long userId) {
        List<Favorite> favorites = myList(userId);
        if (favorites.isEmpty()) return new ArrayList<>();
        List<Long> bookIds = favorites.stream().map(Favorite::getBookId).distinct().collect(Collectors.toList());
        Map<Long, Book> bookMap = bookMapper.selectBatchIds(bookIds)
                .stream().collect(Collectors.toMap(Book::getId, b -> b, (a, b) -> a));
        return favorites.stream().map(f -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", f.getId());
            map.put("bookId", f.getBookId());
            map.put("userId", f.getUserId());
            map.put("createTime", f.getCreateTime());
            Book book = bookMap.get(f.getBookId());
            if (book != null) {
                map.put("bookName", book.getName());
                map.put("bookAuthor", book.getAuthor());
                map.put("bookImage", book.getImage());
            }
            return map;
        }).collect(Collectors.toList());
    }
}
