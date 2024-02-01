package com.lcy.ky.mapper;

import com.lcy.ky.entity.UserJxbIncomeEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-17
 */
public interface UserJxbIncomeMapper extends BaseMapper<UserJxbIncomeEntity> {
    int batchInsert(List<UserJxbIncomeEntity> lists);
}
