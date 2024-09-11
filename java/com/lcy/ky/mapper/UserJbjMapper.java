package com.lcy.ky.mapper;

import com.lcy.ky.entity.UserJbjEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lcy.ky.entity.UserProductEntity;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-02-06
 */
public interface UserJbjMapper extends BaseMapper<UserJbjEntity> {
    int batchUpdatePurchaseSucc(List<UserJbjEntity> list);
}
