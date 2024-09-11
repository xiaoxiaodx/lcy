package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserCardEntity;
import com.lcy.ky.entity.UserJbjEntity;
import com.lcy.ky.mapper.UserJbjMapper;
import com.lcy.ky.service.UserJbjService;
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
 * @since 2024-02-06
 */
@Service
public class UserJbjServiceImpl extends ServiceImpl<UserJbjMapper, UserJbjEntity> implements UserJbjService {

    @Autowired
    UserJbjMapper userJbjMapper;
    @Override
    public int batchUpdatePurchaseSucc(List<UserJbjEntity> list) {
        return userJbjMapper.batchUpdatePurchaseSucc(list);
    }
}
