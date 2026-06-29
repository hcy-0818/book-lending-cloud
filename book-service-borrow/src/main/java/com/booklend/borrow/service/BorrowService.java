package com.booklend.borrow.service;

import com.booklend.borrow.dto.BorrowHistoryDTO;
import java.util.List;

public interface BorrowService {

    /**
     * 借书
     * @param userId 用户ID
     * @param bookId 书籍ID
     */
    void borrow(Long userId, Long bookId);

    /**
     * 还书
     * @param userId 用户ID
     * @param borrowId 借阅记录ID
     */
    void returnBook(Long userId, Long borrowId);

    /**
     * 借阅历史（含书籍信息）
     * @param userId 用户ID
     * @return 借阅历史列表
     */
    List<BorrowHistoryDTO> history(Long userId);

    /**
     * 当前借阅中（status=0）
     * @param userId 用户ID
     * @return 借阅中列表
     */
    List<BorrowHistoryDTO> current(Long userId);

    /**
     * 超期未还列表（超期14天且status=0）
     * @return 超期未还列表
     */
    List<BorrowHistoryDTO> overdue();

    /**
     * 全部借阅中（管理员视角）
     * @return 所有借阅中记录
     */
    List<BorrowHistoryDTO> allCurrent();

    /**
     * 全部借阅历史（管理员视角）
     * @return 所有借阅历史记录
     */
    List<BorrowHistoryDTO> allHistory();
}
