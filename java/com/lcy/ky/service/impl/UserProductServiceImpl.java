package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserProductEntity;
import com.lcy.ky.entity.UserShareEntity;
import com.lcy.ky.mapper.UserProductMapper;
import com.lcy.ky.service.UserProductService;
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
 * @since 2024-01-15
 */
@Service
public class UserProductServiceImpl extends ServiceImpl<UserProductMapper, UserProductEntity> implements UserProductService {

    @Autowired
    UserProductMapper userProductMapper;

    public int batchInsert(List<UserProductEntity> list)
    {
        return userProductMapper.batchInsert(list);
    }
    public int batchUpdateIncomeTime(List<UserProductEntity> list){
        return userProductMapper.batchUpdateIncomeTime(list);
    }

    @Override
    public int batchUpdatePurchaseSucc(List<UserProductEntity> list) {
        return userProductMapper.batchUpdatePurchaseSucc(list);
    }
}
