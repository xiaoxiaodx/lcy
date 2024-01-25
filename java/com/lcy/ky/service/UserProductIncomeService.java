package com.lcy.ky.service;

import com.lcy.ky.entity.UserCardIncomeEntity;
import com.lcy.ky.entity.UserProductIncomeEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcy.ky.mapper.UserProductIncomeMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-16
 */
public interface UserProductIncomeService extends IService<UserProductIncomeEntity> {

    public int batchInsert(List<UserProductIncomeEntity> incomes);
}
