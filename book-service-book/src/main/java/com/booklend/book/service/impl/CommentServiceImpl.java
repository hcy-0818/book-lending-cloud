package com.booklend.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.booklend.book.mapper.PinglunMapper;
import com.booklend.book.service.CommentService;
import com.booklend.common.entity.Pinglun;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<PinglunMapper, Pinglun> implements CommentService {

    @Override
    public List<Pinglun> listByBookId(Long bookId) {
        LambdaQueryWrapper<Pinglun> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Pinglun::getBookId, bookId)
                .orderByDesc(Pinglun::getCreateTime);
        return list(wrapper);
    }

    @Override
    public boolean add(Pinglun pinglun) {
        return save(pinglun);
    }

    @Override
    public boolean delete(Long id, Long userId) {
        Pinglun pinglun = getById(id);
        if (pinglun == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!pinglun.getUserId().equals(userId)) {
            throw new RuntimeException("只能删除自己的评论");
        }
        return removeById(id);
    }
}
