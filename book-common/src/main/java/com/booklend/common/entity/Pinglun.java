package com.booklend.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("pinglun")
public class Pinglun {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private Long bookId;
    private String content;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
