package com.lcy.ky.service;

import com.lcy.ky.entity.UserCardEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcy.ky.entity.UserProductEntity;

import java.util.List;

/**
 * <p>
 * 产品：卡 服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface UserCardService extends IService<UserCardEntity> {

    int batchUpdateIncomeTime(List<UserCardEntity> list);

    int batchInsert(List<UserCardEntity> list);

    int batchUpdatePurchaseSucc(List<UserCardEntity> list);

}
