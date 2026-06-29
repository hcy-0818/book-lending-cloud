package com.booklend.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("discuss_comment")
public class DiscussComment {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private Long topicId;
    private String content;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private Integer likeCount;

    @TableField(exist = false)
    private Boolean liked;
}
