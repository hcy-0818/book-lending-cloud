package com.booklend.book.service;

import com.booklend.common.entity.Banner;
import com.booklend.common.entity.BorrowRules;
import com.booklend.common.entity.Gonggao;
import java.util.List;

public interface HomeService {

    /* ========== Banner 轮播图 ========== */

    List<Banner> bannerList();

    boolean bannerAdd(Banner banner);

    boolean bannerDelete(Long id);

    /* ========== Gonggao 公告 ========== */

    List<Gonggao> gonggaoList();

    boolean gonggaoAdd(Gonggao gonggao);

    boolean gonggaoUpdate(Gonggao gonggao);

    boolean gonggaoDelete(Long id);

    /* ========== BorrowRules 借阅须知 ========== */

    List<BorrowRules> rulesList();

    boolean rulesAdd(BorrowRules rules);

    boolean rulesUpdate(BorrowRules rules);

    boolean rulesDelete(Long id);
}
