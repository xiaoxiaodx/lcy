package com.lcy.ky.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.ky.entity.FudaiEntity;
import com.lcy.ky.mapper.FudaiMapper;
import com.lcy.ky.service.FudaiService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@Service
public class FudaiServiceImpl extends ServiceImpl<FudaiMapper, FudaiEntity> implements FudaiService {

    @Autowired
    RedissonClient redissonClient;

    @Override
    synchronized public void updateInventory(int count) {


        FudaiEntity fudaiEntity = baseMapper.selectById(1);
        int curcount = fudaiEntity.getInventory();
        curcount += count;
        UpdateWrapper<FudaiEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", 1) // 设置更新条件，这里是用户ID等于userId
                .set("inventory", curcount); // 设置要更新的字段email为newEmail
        baseMapper.update(null, updateWrapper);


    }

}
