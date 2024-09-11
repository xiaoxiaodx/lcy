package com.lcy.ky.mapper;

import com.lcy.ky.entity.UserCardEntity;
import com.lcy.ky.entity.UserProductEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lcy.ky.entity.UserShareEntity;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-15
 */
public interface UserProductMapper extends BaseMapper<UserProductEntity> {
    public int batchUpdateIncomeTime(List<UserProductEntity> list);
    int batchInsert(List<UserProductEntity> list);

    int batchUpdatePurchaseSucc(List<UserProductEntity> list);
}
