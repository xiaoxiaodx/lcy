package com.lcy.ky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lcy.ky.entity.UserJbjIncomeEntity;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface UserJbjIncomeMapper extends BaseMapper<UserJbjIncomeEntity> {
    int batchInsert(List<UserJbjIncomeEntity> list);

}
