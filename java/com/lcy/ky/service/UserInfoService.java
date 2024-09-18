package com.lcy.ky.service;

import com.lcy.ky.entity.UserInfoEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface UserInfoService extends IService<UserInfoEntity> {

//    public int batchUpdateIpo(List<UserInfoEntity> list);//批量更新上市股
//
//    int batchUpdateJbjNextIncomeTime(List<UserInfoEntity> list);//批量jbj下一次收益时间
//
//    public int batchUpdateCash(List<UserInfoEntity> list);//批量更新现金
//
//    public int batchUpdateJxbIncome(List<UserInfoEntity> list);//批量更新JXB余额
//
//    public int batchUpdateAchievement(List<UserInfoEntity> list);//批量更新业绩
//
//
//    List<UserInfoEntity> batchSelectByParenId(List<Integer> ids);

    //购买成功的收益，包含团队奖励和推广奖励 以及 产品日收益：money 增加为正 减少为负
    //上锁
    void updateUserWithdrawalBalance(int id, double money);//money 增加为正 减少为负
    UserInfoEntity getUserWithdrawalBalance(int id);


    void updateUserShareCount(int id,int count);
    void updateUserLicaiCount(int id,int count);

    void updateUserFudaiIncome(int id, int mney);

    void updateUserFudaiActiveCount(int id, int count);
}
