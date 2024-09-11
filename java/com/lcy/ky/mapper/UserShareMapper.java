package com.lcy.ky.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lcy.ky.entity.UserCardEntity;
import com.lcy.ky.entity.UserShareEntity;

import java.util.List;

/**
 * <p>
 * 股份售卖 Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface UserShareMapper extends BaseMapper<UserShareEntity> {
    int batchUpdateIncomeTime(List<UserShareEntity> list);
    int batchUpdatePurchaseSucc(List<UserShareEntity> list);
    int batchInsert(List<UserShareEntity> list);
}
