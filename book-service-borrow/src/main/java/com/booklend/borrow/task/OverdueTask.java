package com.booklend.borrow.task;

import com.booklend.borrow.dto.BorrowHistoryDTO;
import com.booklend.borrow.service.BorrowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OverdueTask {

    private final BorrowService borrowService;

    /**
     * 每天9点执行超期提醒
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void remindOverdue() {
        log.info("========== 超期未还提醒开始 ==========");
        List<BorrowHistoryDTO> overdueList = borrowService.overdue();
        if (overdueList.isEmpty()) {
            log.info("当前无超期未还记录");
        } else {
            log.warn("超期14天以上未归还数量: {}", overdueList.size());
            for (BorrowHistoryDTO item : overdueList) {
                log.warn("超期记录: borrowId={}, userId关联记录, bookName={}, borrowTime={}, 已超期天数={}天",
                        item.getId(),
                        item.getBookName(),
                        item.getBorrowTime(),
                        java.time.temporal.ChronoUnit.DAYS.between(item.getBorrowTime(), java.time.LocalDateTime.now()));
            }
        }
        log.info("========== 超期未还提醒结束 ==========");
    }
}
