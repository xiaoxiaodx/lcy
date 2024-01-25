package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserCardIncomeEntity;
import com.lcy.ky.entity.UserShareIncomeEntity;
import com.lcy.ky.mapper.UserShareIncomeMapper;
import com.lcy.ky.service.UserShareIncomeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
public class UserShareIncomeServiceImpl extends ServiceImpl<UserShareIncomeMapper, UserShareIncomeEntity> implements UserShareIncomeService {



    @Override
    public int batchInsert(List<UserShareIncomeEntity> incomes) {
        return 0;
    }
}
