package com.booklend.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("discuss_topic")
public class DiscussTopic {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String title;
    private String category;
    private String image;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private Integer commentCount;

    @TableField(exist = false)
    private Integer likeCount;
}
