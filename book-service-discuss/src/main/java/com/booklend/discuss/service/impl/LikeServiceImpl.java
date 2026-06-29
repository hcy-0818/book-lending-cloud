package com.booklend.discuss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.booklend.common.entity.Dianzan;
import com.booklend.discuss.mapper.DianzanMapper;
import com.booklend.discuss.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final DianzanMapper dianzanMapper;

    @Override
    public boolean toggle(Long commentId, Long userId) {
        LambdaQueryWrapper<Dianzan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dianzan::getDiscussCommentId, commentId)
                .eq(Dianzan::getUserId, userId);
        Dianzan dianzan = dianzanMapper.selectOne(wrapper);
        if (dianzan != null) {
            dianzanMapper.deleteById(dianzan.getId());
            return false;
        } else {
            Dianzan newDianzan = new Dianzan();
            newDianzan.setUserId(userId);
            newDianzan.setDiscussCommentId(commentId);
            dianzanMapper.insert(newDianzan);
            return true;
        }
    }

    @Override
    public boolean check(Long commentId, Long userId) {
        LambdaQueryWrapper<Dianzan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dianzan::getDiscussCommentId, commentId)
                .eq(Dianzan::getUserId, userId);
        return dianzanMapper.selectCount(wrapper) > 0;
    }
}
