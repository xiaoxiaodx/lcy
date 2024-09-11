package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.entity.UserProductEntity;
import com.lcy.ky.entity.UserShareEntity;
import com.lcy.ky.mapper.UserShareMapper;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcy.ky.service.UserShareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 股份售卖 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Service
public class UserShareServiceImpl extends ServiceImpl<UserShareMapper, UserShareEntity> implements UserShareService {

    @Autowired
    UserShareMapper userShareMapper;

    public int batchUpdateIncomeTime(List<UserShareEntity> list){
        return userShareMapper.batchUpdateIncomeTime(list);
    }
    public int batchInsert(List<UserShareEntity> list){
        return userShareMapper.batchInsert(list);
    }
    @Override
    public int batchUpdatePurchaseSucc(List<UserShareEntity> list) {
        return userShareMapper.batchUpdatePurchaseSucc(list);
    }
}
