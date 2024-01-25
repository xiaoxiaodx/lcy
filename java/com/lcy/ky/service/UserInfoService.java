package com.lcy.ky.service;

import com.lcy.ky.entity.UserInfoEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface UserInfoService extends IService<UserInfoEntity> {

    public int batchUpdateIpo(List<UserInfoEntity> list);//批量更新上市股

    public int batchUpdateCash(List<UserInfoEntity> list);//批量更新现金

    public int batchUpdateJxbIncome(List<UserInfoEntity> list);//批量更新JXB余额
    public int batchUpdateAchievement(List<UserInfoEntity> list);//批量更新业绩

    public List<UserInfoEntity> selectUserProperty();

    List<UserInfoEntity> batchSelectByParenId(List<Integer> ids);
}
