package com.lcy.ky.service;

import com.lcy.ky.entity.UserCardIncomeEntity;
import com.lcy.ky.entity.UserShareIncomeEntity;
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
public interface UserShareIncomeService extends IService<UserShareIncomeEntity> {
    public int batchInsert(List<UserShareIncomeEntity> incomes);
}
