package com.lcy.ky.mapper;

import com.lcy.ky.entity.UserCardEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lcy.ky.entity.UserJbjEntity;

import java.util.List;

/**
 * <p>
 * 产品：卡 Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface UserCardMapper extends BaseMapper<UserCardEntity> {

    public int batchUpdateIncomeTime(List<UserCardEntity> list);
    int batchInsert(List<UserCardEntity> list);

    int batchUpdatePurchaseSucc(List<UserCardEntity> list);
}
