package com.booklend.borrow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.booklend.borrow.dto.BorrowHistoryDTO;
import com.booklend.borrow.mapper.BookMapper;
import com.booklend.borrow.mapper.JieshuMapper;
import com.booklend.borrow.mapper.UserMapper;
import com.booklend.borrow.service.BorrowService;
import com.booklend.common.entity.Book;
import com.booklend.common.entity.Jieshu;
import com.booklend.common.entity.User;
import com.booklend.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowServiceImpl implements BorrowService {

    private final JieshuMapper jieshuMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void borrow(Long userId, Long bookId) {
        // 1. 查book表库存
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BizException("书籍不存在");
        }
        if (book.getStock() == null || book.getStock() <= 0) {
            throw new BizException("库存不足，无法借阅");
        }

        // 2. 检查是否已借过此书未还
        Long count = jieshuMapper.selectCount(new LambdaQueryWrapper<Jieshu>()
                .eq(Jieshu::getUserId, userId)
                .eq(Jieshu::getBookId, bookId)
                .eq(Jieshu::getStatus, 0));
        if (count != null && count > 0) {
            throw new BizException("您已借过此书且尚未归还");
        }

        // 3. 扣减库存
        book.setStock(book.getStock() - 1);
        bookMapper.update(null, new LambdaUpdateWrapper<Book>()
                .eq(Book::getId, bookId)
                .set(Book::getStock, book.getStock()));

        // 4. 创建借阅记录
        Jieshu jieshu = new Jieshu();
        jieshu.setUserId(userId);
        jieshu.setBookId(bookId);
        jieshu.setBorrowTime(LocalDateTime.now());
        jieshu.setStatus(0);
        jieshuMapper.insert(jieshu);

        log.info("借阅成功: userId={}, bookId={}, borrowId={}", userId, bookId, jieshu.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long userId, Long borrowId) {
        // 1. 查jieshu记录
        Jieshu jieshu = jieshuMapper.selectById(borrowId);
        if (jieshu == null) {
            throw new BizException("借阅记录不存在");
        }
        if (!jieshu.getUserId().equals(userId)) {
            throw new BizException("无权操作他人的借阅记录");
        }
        if (jieshu.getStatus() == 1) {
            throw new BizException("该借阅记录已归还");
        }

        // 2. 更新借阅状态
        jieshu.setStatus(1);
        jieshu.setReturnTime(LocalDateTime.now());
        jieshuMapper.update(null, new LambdaUpdateWrapper<Jieshu>()
                .eq(Jieshu::getId, borrowId)
                .set(Jieshu::getStatus, 1)
                .set(Jieshu::getReturnTime, jieshu.getReturnTime()));

        // 3. 恢复库存
        Book book = bookMapper.selectById(jieshu.getBookId());
        if (book != null) {
            bookMapper.update(null, new LambdaUpdateWrapper<Book>()
                    .eq(Book::getId, book.getId())
                    .set(Book::getStock, book.getStock() + 1));
        }

        log.info("还书成功: userId={}, borrowId={}, bookId={}", userId, borrowId, jieshu.getBookId());
    }

    @Override
    public List<BorrowHistoryDTO> history(Long userId) {
        List<Jieshu> jieshuList = jieshuMapper.selectList(new LambdaQueryWrapper<Jieshu>()
                .eq(Jieshu::getUserId, userId)
                .eq(Jieshu::getStatus, 1)
                .orderByDesc(Jieshu::getCreateTime));
        return toDTOList(jieshuList);
    }

    @Override
    public List<BorrowHistoryDTO> current(Long userId) {
        List<Jieshu> jieshuList = jieshuMapper.selectList(new LambdaQueryWrapper<Jieshu>()
                .eq(Jieshu::getUserId, userId)
                .eq(Jieshu::getStatus, 0)
                .orderByDesc(Jieshu::getCreateTime));

        return toDTOList(jieshuList);
    }

    @Override
    public List<BorrowHistoryDTO> overdue() {
        LocalDateTime fourteenDaysAgo = LocalDateTime.now().minusDays(14);
        List<Jieshu> jieshuList = jieshuMapper.selectList(new LambdaQueryWrapper<Jieshu>()
                .eq(Jieshu::getStatus, 0)
                .lt(Jieshu::getBorrowTime, fourteenDaysAgo)
                .orderByAsc(Jieshu::getBorrowTime));

        return toDTOList(jieshuList);
    }

    @Override
    public List<BorrowHistoryDTO> allCurrent() {
        List<Jieshu> jieshuList = jieshuMapper.selectList(new LambdaQueryWrapper<Jieshu>()
                .eq(Jieshu::getStatus, 0)
                .orderByDesc(Jieshu::getCreateTime));
        return toDTOList(jieshuList);
    }

    @Override
    public List<BorrowHistoryDTO> allHistory() {
        List<Jieshu> jieshuList = jieshuMapper.selectList(new LambdaQueryWrapper<Jieshu>()
                .eq(Jieshu::getStatus, 1)
                .orderByDesc(Jieshu::getCreateTime));
        return toDTOList(jieshuList);
    }

    /**
     * 将Jieshu列表转为BorrowHistoryDTO列表，关联book表查书名等信息
     */
    private List<BorrowHistoryDTO> toDTOList(List<Jieshu> jieshuList) {
        if (jieshuList == null || jieshuList.isEmpty()) {
            return new ArrayList<>();
        }

        // 收集所有bookId
        List<Long> bookIds = jieshuList.stream()
                .map(Jieshu::getBookId)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询书籍
        List<Book> books = bookMapper.selectBatchIds(bookIds);
        Map<Long, Book> bookMap = books.stream()
                .collect(Collectors.toMap(Book::getId, b -> b, (b1, b2) -> b1));

        // 批量查询用户
        List<Long> userIds = jieshuList.stream().map(Jieshu::getUserId).distinct().collect(Collectors.toList());
        Map<Long, User> userMap = new java.util.HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            if (users != null) users.forEach(u -> userMap.put(u.getId(), u));
        }

        // 组装DTO
        return jieshuList.stream().map(j -> {
            BorrowHistoryDTO dto = new BorrowHistoryDTO();
            dto.setId(j.getId());
            dto.setBookId(j.getBookId());
            dto.setUserId(j.getUserId());
            dto.setBorrowTime(j.getBorrowTime());
            dto.setReturnTime(j.getReturnTime());
            dto.setStatus(j.getStatus());

            Book book = bookMap.get(j.getBookId());
            if (book != null) {
                dto.setBookName(book.getName());
                dto.setBookAuthor(book.getAuthor());
                dto.setBookImage(book.getImage());
            }
            User u = userMap.get(j.getUserId());
            dto.setUserName(u != null ? u.getName() : "未知");
            dto.setUserOpenid(u != null ? u.getOpenid() : "未知");
            return dto;
        }).collect(Collectors.toList());
    }
}
