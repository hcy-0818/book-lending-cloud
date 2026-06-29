package com.booklend.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.booklend.book.mapper.BannerMapper;
import com.booklend.book.mapper.BorrowRulesMapper;
import com.booklend.book.mapper.GonggaoMapper;
import com.booklend.book.service.HomeService;
import com.booklend.common.entity.Banner;
import com.booklend.common.entity.BorrowRules;
import com.booklend.common.entity.Gonggao;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HomeServiceImpl implements HomeService {

    private final BannerMapper bannerMapper;
    private final GonggaoMapper gonggaoMapper;
    private final BorrowRulesMapper borrowRulesMapper;

    public HomeServiceImpl(BannerMapper bannerMapper, GonggaoMapper gonggaoMapper, BorrowRulesMapper borrowRulesMapper) {
        this.bannerMapper = bannerMapper;
        this.gonggaoMapper = gonggaoMapper;
        this.borrowRulesMapper = borrowRulesMapper;
    }

    /* ========== Banner ========== */

    @Override
    public List<Banner> bannerList() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Banner::getSort);
        return bannerMapper.selectList(wrapper);
    }

    @Override
    public boolean bannerAdd(Banner banner) {
        return bannerMapper.insert(banner) > 0;
    }

    @Override
    public boolean bannerDelete(Long id) {
        return bannerMapper.deleteById(id) > 0;
    }

    /* ========== Gonggao ========== */

    @Override
    public List<Gonggao> gonggaoList() {
        LambdaQueryWrapper<Gonggao> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Gonggao::getCreateTime);
        return gonggaoMapper.selectList(wrapper);
    }

    @Override
    public boolean gonggaoAdd(Gonggao gonggao) {
        return gonggaoMapper.insert(gonggao) > 0;
    }

    @Override
    public boolean gonggaoUpdate(Gonggao gonggao) {
        return gonggaoMapper.updateById(gonggao) > 0;
    }

    @Override
    public boolean gonggaoDelete(Long id) {
        return gonggaoMapper.deleteById(id) > 0;
    }

    /* ========== BorrowRules ========== */

    @Override
    public List<BorrowRules> rulesList() {
        LambdaQueryWrapper<BorrowRules> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(BorrowRules::getCreateTime);
        return borrowRulesMapper.selectList(wrapper);
    }

    @Override
    public boolean rulesAdd(BorrowRules rules) {
        return borrowRulesMapper.insert(rules) > 0;
    }

    @Override
    public boolean rulesUpdate(BorrowRules rules) {
        return borrowRulesMapper.updateById(rules) > 0;
    }

    @Override
    public boolean rulesDelete(Long id) {
        return borrowRulesMapper.deleteById(id) > 0;
    }
}
