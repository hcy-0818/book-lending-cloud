package com.booklend.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dianzan")
public class Dianzan {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private Long discussCommentId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
