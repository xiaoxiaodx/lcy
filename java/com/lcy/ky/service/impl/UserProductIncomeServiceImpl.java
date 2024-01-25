package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserCardIncomeEntity;
import com.lcy.ky.entity.UserProductIncomeEntity;
import com.lcy.ky.mapper.UserProductIncomeMapper;
import com.lcy.ky.service.UserProductIncomeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-16
 */
@Service
public class UserProductIncomeServiceImpl extends ServiceImpl<UserProductIncomeMapper, UserProductIncomeEntity> implements UserProductIncomeService {

    @Autowired
    UserProductIncomeMapper userProductIncomeMapper;

    public int batchInsert(List<UserProductIncomeEntity> incomes){

        return userProductIncomeMapper.batchInsert(incomes);

    }



}
