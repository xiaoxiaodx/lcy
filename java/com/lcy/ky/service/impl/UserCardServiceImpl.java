package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserCardEntity;
import com.lcy.ky.mapper.UserCardMapper;
import com.lcy.ky.service.UserCardService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 产品：卡 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Service
public class UserCardServiceImpl extends ServiceImpl<UserCardMapper, UserCardEntity> implements UserCardService {

    @Autowired
    UserCardMapper userCardMapper;


    @Override
    public int batchUpdateIncomeTime(List<UserCardEntity> list) {
        return userCardMapper.batchUpdateIncomeTime(list);
    }


    public int batchInsert(List<UserCardEntity> list) {
        return userCardMapper.batchInsert(list);
    }

    @Override
    public int batchUpdatePurchaseSucc(List<UserCardEntity> list) {
        return userCardMapper.batchUpdatePurchaseSucc(list);
    }
}
