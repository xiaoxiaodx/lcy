package com.lcy.ky.mapper;

import com.lcy.ky.entity.UserCardIncomeEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-16
 */
public interface UserCardIncomeMapper extends BaseMapper<UserCardIncomeEntity> {

    public int batchInsert(List<UserCardIncomeEntity> incomes);
}
