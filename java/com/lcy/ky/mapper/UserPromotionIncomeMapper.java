package com.lcy.ky.mapper;

import com.lcy.ky.entity.UserPromotionIncomeEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-17
 */
public interface UserPromotionIncomeMapper extends BaseMapper<UserPromotionIncomeEntity> {
    public int batchInsert(List<UserPromotionIncomeEntity> list);


    public List<UserPromotionIncomeEntity> batchSelectByIncomeUserid(List<Integer> ids);

}
