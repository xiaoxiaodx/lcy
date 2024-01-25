package com.lcy.ky.service;

import com.lcy.ky.entity.UserCardIncomeEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-16
 */
public interface UserCardIncomeService extends IService<UserCardIncomeEntity> {
    public int batchInsert(List<UserCardIncomeEntity> incomes);
}
