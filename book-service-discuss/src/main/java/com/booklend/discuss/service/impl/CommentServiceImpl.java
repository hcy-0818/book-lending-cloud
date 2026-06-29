package com.booklend.discuss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.booklend.common.entity.Dianzan;
import com.booklend.common.entity.DiscussComment;
import com.booklend.common.exception.BizException;
import com.booklend.discuss.mapper.DianzanMapper;
import com.booklend.discuss.mapper.DiscussCommentMapper;
import com.booklend.discuss.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final DiscussCommentMapper discussCommentMapper;
    private final DianzanMapper dianzanMapper;

    @Override
    public List<DiscussComment> listByTopicId(Long topicId, Long userId) {
        List<DiscussComment> comments = discussCommentMapper.selectList(
            new LambdaQueryWrapper<DiscussComment>()
                .eq(DiscussComment::getTopicId, topicId)
                .orderByAsc(DiscussComment::getCreateTime)
        );
        if (comments.isEmpty()) return comments;

        // 批量查点赞数
        List<Long> commentIds = comments.stream().map(DiscussComment::getId).collect(Collectors.toList());
        List<Dianzan> allLikes = dianzanMapper.selectList(
            new LambdaQueryWrapper<Dianzan>().in(Dianzan::getDiscussCommentId, commentIds)
        );
        // 按 commentId 分组计数
        Map<Long, Long> likeCountMap = allLikes.stream()
            .collect(Collectors.groupingBy(Dianzan::getDiscussCommentId, Collectors.counting()));

        // 当前用户是否点赞
        Set<Long> userLiked = Collections.emptySet();
        if (userId != null) {
            userLiked = dianzanMapper.selectList(
                new LambdaQueryWrapper<Dianzan>()
                    .eq(Dianzan::getUserId, userId)
                    .in(Dianzan::getDiscussCommentId, commentIds)
            ).stream().map(Dianzan::getDiscussCommentId).collect(Collectors.toSet());
        }

        for (DiscussComment c : comments) {
            c.setLikeCount(likeCountMap.getOrDefault(c.getId(), 0L).intValue());
            c.setLiked(userLiked.contains(c.getId()));
        }
        return comments;
    }

    @Override
    public DiscussComment add(DiscussComment comment) {
        discussCommentMapper.insert(comment);
        return comment;
    }

    @Override
    public void delete(Long id, Long userId) {
        DiscussComment comment = discussCommentMapper.selectById(id);
        if (comment == null) throw new BizException("评论不存在");
        if (!comment.getUserId().equals(userId)) throw new BizException("无权删除他人评论");
        discussCommentMapper.deleteById(id);
    }
}
