package com.booklend.discuss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booklend.common.entity.Dianzan;
import com.booklend.common.entity.DiscussComment;
import com.booklend.common.entity.DiscussTopic;
import com.booklend.discuss.mapper.DianzanMapper;
import com.booklend.discuss.mapper.DiscussCommentMapper;
import com.booklend.discuss.mapper.DiscussTopicMapper;
import com.booklend.discuss.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements TopicService {

    private final DiscussTopicMapper discussTopicMapper;
    private final DiscussCommentMapper discussCommentMapper;
    private final DianzanMapper dianzanMapper;

    @Override
    public Page<DiscussTopic> list(Integer page, Integer size, String category) {
        Page<DiscussTopic> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<DiscussTopic> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(category)) {
            wrapper.eq(DiscussTopic::getCategory, category);
        }
        wrapper.orderByDesc(DiscussTopic::getCreateTime);
        Page<DiscussTopic> result = discussTopicMapper.selectPage(pageParam, wrapper);
        for (DiscussTopic topic : result.getRecords()) {
            Long commentCount = discussCommentMapper.selectCount(
                new LambdaQueryWrapper<DiscussComment>().eq(DiscussComment::getTopicId, topic.getId())
            );
            topic.setCommentCount(commentCount.intValue());
            // 该主题下所有评论的点赞总数
            List<Long> commentIds = discussCommentMapper.selectList(
                new LambdaQueryWrapper<DiscussComment>().select(DiscussComment::getId)
                    .eq(DiscussComment::getTopicId, topic.getId())
            ).stream().map(DiscussComment::getId).collect(Collectors.toList());
            Long likeCount = commentIds.isEmpty() ? 0L : dianzanMapper.selectCount(
                new LambdaQueryWrapper<Dianzan>().in(Dianzan::getDiscussCommentId, commentIds)
            );
            topic.setLikeCount(likeCount.intValue());
        }
        return result;
    }

    @Override
    public Map<String, Object> detail(Long id) {
        DiscussTopic topic = discussTopicMapper.selectById(id);
        if (topic == null) {
            return null;
        }
        LambdaQueryWrapper<DiscussComment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(DiscussComment::getTopicId, id)
                .orderByAsc(DiscussComment::getCreateTime);
        List<DiscussComment> comments = discussCommentMapper.selectList(commentWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("topic", topic);
        result.put("comments", comments);
        return result;
    }

    @Override
    public DiscussTopic create(DiscussTopic topic) {
        discussTopicMapper.insert(topic);
        return topic;
    }

    @Override
    public DiscussTopic update(DiscussTopic topic) {
        discussTopicMapper.updateById(topic);
        return discussTopicMapper.selectById(topic.getId());
    }

    @Override
    public void delete(Long id) {
        discussTopicMapper.deleteById(id);
    }
}
