package com.lcy.ky.service;

import com.lcy.ky.entity.PromotionEntity;
import com.lcy.ky.entity.UserPromotionIncomeEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcy.ky.entity.http.TeamIncomeInfo;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-17
 */
public interface UserPromotionIncomeService extends IService<UserPromotionIncomeEntity> {

    int batchInsert(List<UserPromotionIncomeEntity> list);
    TeamIncomeInfo team(Integer userid);


}
