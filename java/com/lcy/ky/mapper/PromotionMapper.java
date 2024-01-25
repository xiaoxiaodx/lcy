package com.lcy.ky.mapper;

import com.lcy.ky.entity.PromotionEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 推广奖励设置	 Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface PromotionMapper extends BaseMapper<PromotionEntity> {
    List<PromotionEntity> batchSelectByIncomeUserid(List<Integer> ids);
}
