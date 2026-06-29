package com.booklend.borrow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BorrowHistoryDTO {
    private Long id;
    private Long bookId;
    private Long userId;
    private String bookName;
    private String bookAuthor;
    private String bookImage;
    private String userName;
    private String userOpenid;
    private LocalDateTime borrowTime;
    private LocalDateTime returnTime;
    private Integer status;
}
