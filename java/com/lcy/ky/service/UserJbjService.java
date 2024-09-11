package com.lcy.ky.service;

import com.lcy.ky.entity.UserCardEntity;
import com.lcy.ky.entity.UserJbjEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-02-06
 */
public interface UserJbjService extends IService<UserJbjEntity> {
    int batchUpdatePurchaseSucc(List<UserJbjEntity> list);
}
