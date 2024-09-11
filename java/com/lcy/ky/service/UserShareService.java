package com.lcy.ky.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.entity.UserJbjEntity;
import com.lcy.ky.entity.UserProductEntity;
import com.lcy.ky.entity.UserShareEntity;

import java.util.List;

/**
 * <p>
 * 股份售卖 服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface UserShareService extends IService<UserShareEntity> {
    public int batchUpdateIncomeTime(List<UserShareEntity> list);

    int batchInsert(List<UserShareEntity> list);

    int batchUpdatePurchaseSucc(List<UserShareEntity> list);

}
