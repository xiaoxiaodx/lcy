package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserJxbIncomeEntity;
import com.lcy.ky.mapper.UserJxbIncomeMapper;
import com.lcy.ky.service.UserJxbIncomeService;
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
 * @since 2024-01-17
 */
@Service
public class UserJxbIncomeServiceImpl extends ServiceImpl<UserJxbIncomeMapper, UserJxbIncomeEntity> implements UserJxbIncomeService {

    @Autowired
    UserJxbIncomeMapper jxbIncomeMapper;

    @Override
    public int batchInsert(List<UserJxbIncomeEntity> lists) {
        return jxbIncomeMapper.batchInsert(lists);
    }
}
