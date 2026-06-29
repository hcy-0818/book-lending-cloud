package com.booklend.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.booklend.common.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
