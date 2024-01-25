package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserCardIncomeEntity;
import com.lcy.ky.mapper.UserCardIncomeMapper;
import com.lcy.ky.mapper.UserCardMapper;
import com.lcy.ky.service.UserCardIncomeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-16
 */
@Service
public class UserCardIncomeServiceImpl extends ServiceImpl<UserCardIncomeMapper, UserCardIncomeEntity> implements UserCardIncomeService {

    @Autowired
    UserCardIncomeMapper userCardIncomeMapper;

    public int batchInsert(List<UserCardIncomeEntity> incomes) {
        return userCardIncomeMapper.batchInsert(incomes);
    }
}
