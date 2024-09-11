package com.lcy.ky.service;

import com.lcy.ky.entity.UserCardEntity;
import com.lcy.ky.entity.UserProductEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-15
 */
public interface UserProductService extends IService<UserProductEntity> {
    int batchUpdateIncomeTime(List<UserProductEntity> list);

    int batchInsert(List<UserProductEntity> list);
    int batchUpdatePurchaseSucc(List<UserProductEntity> list);
}
