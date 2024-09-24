package com.lcy.lt.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.ShareholdingEntity;
import com.lcy.lt.mapper.ShareholdingMapper;
import com.lcy.lt.service.ShareholdingService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 股权 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@Service
public class ShareholdingServiceImpl extends ServiceImpl<ShareholdingMapper, ShareholdingEntity> implements ShareholdingService {


    @Autowired
    RedissonClient redissonClient;

    @Override
    synchronized public void updateInventory(int count) {


        ShareholdingEntity shareholdingEntity = baseMapper.selectById(1);
        int curcount = shareholdingEntity.getInventory();
        curcount += count;
        UpdateWrapper<ShareholdingEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", 1) // 设置更新条件，这里是用户ID等于userId
                .set("inventory", curcount); // 设置要更新的字段email为newEmail
        baseMapper.update(null, updateWrapper);


    }

}
