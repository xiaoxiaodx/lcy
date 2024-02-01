package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserJbjIncomeEntity;
import com.lcy.ky.mapper.UserJbjIncomeMapper;
import com.lcy.ky.service.UserJbjIncomeService;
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
 * @since 2024-01-11
 */
@Service
public class JbjRecordServiceImpl extends ServiceImpl<UserJbjIncomeMapper, UserJbjIncomeEntity> implements UserJbjIncomeService {

    @Autowired
    UserJbjIncomeMapper userJbjIncomeMapper;
    @Override
    public int batchInsert(List<UserJbjIncomeEntity> list) {
        return userJbjIncomeMapper.batchInsert(list);
    }
}
