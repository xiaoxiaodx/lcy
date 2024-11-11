package com.lcy.lt.service;

import com.lcy.lt.entity.UserInfoEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcy.lt.entity.http.TeamIncomeInfo;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface UserInfoService extends IService<UserInfoEntity> {


    //购买成功的收益，包含团队奖励和推广奖励 以及 产品日收益：money 增加为正 减少为负
    //上锁
    void updateUserIncome(int type,int id, double money);//money 增加为正 减少为负
    UserInfoEntity getUserWithdrawalBalance(int id);


    void updateUserShareCount(int id,int count);
    void updateUserLicaiCount(int id,int count);
    void updateUserFundInvestmentCount(int id,int count);
    void updateUserFundReinvestmentCount(int id,int count);
    void updateUserFudaiIncome(int id, int mney);
    void updateFundIncome(int id, int investmentincome, int reinvestmentincome);
    void updateUserFudaiActiveCount(int id, int count);

    TeamIncomeInfo team(int id);
}
