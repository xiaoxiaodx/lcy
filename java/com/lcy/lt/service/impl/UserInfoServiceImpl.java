package com.lcy.lt.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.IncomeConstant;
import com.lcy.lt.entity.UserInfoEntity;
import com.lcy.lt.mapper.UserInfoMapper;
import com.lcy.lt.service.UserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcy.lt.utils.CalculationUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfoEntity> implements UserInfoService {

    @Autowired
    RedissonClient redissonClient;


    public UserInfoEntity getUserWithdrawalBalance(int id) {

        RLock lock = redissonClient.getLock("lock_withdrawal_balance" + id);
        UserInfoEntity userInfoEntity = null;
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                userInfoEntity = baseMapper.selectById(id);


            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
        return userInfoEntity;
    }

    @Override
    public void updateUserIncome(int type, int id, double money) {

        RLock lock = redissonClient.getLock("lock_withdrawal_balance" + id);
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {

                UserInfoEntity userInfoEntity = baseMapper.selectById(id);
                UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", id);// 设置更新条件，这里是用户ID等于userId


                if (type == IncomeConstant.SIGN) {
                    int signcome = userInfoEntity.getSignInIncome();
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));
                    int signcome_new = (int) (signcome + money);
                    updateWrapper.set("sign_in_income", signcome_new);
                    updateWrapper.set("withdrawal_balance", balance_new);

                } else if (type == IncomeConstant.WITHDRAWAL) {//提现时减去
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double balance_new = CalculationUtils.sub(String.valueOf(balance), String.valueOf(money));

                    updateWrapper.set("withdrawal_balance", balance_new);
                } else if (type == IncomeConstant.WITHDRAWAL_TIMEOUT || type == IncomeConstant.WITHDRAWAL_FAIL) {//提现失败或提现超时恢复
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));
                    updateWrapper.set("withdrawal_balance", balance_new);
                } else if (type == IncomeConstant.PRODUCT_LICAI) {

                    double teamproductIncome = userInfoEntity.getTeamProductIncome().doubleValue();
                    int licaiIncome = userInfoEntity.getLichaiIncome();
                    int lichaiIncomeDaily = userInfoEntity.getLichaiIncomeDaily();
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double teamproductIncome_new = CalculationUtils.add(String.valueOf(teamproductIncome), String.valueOf(money));
                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));
                    int licaiIncome_new = (int) (licaiIncome + money);
                    int lichaiIncomeDaily_new = (int) (lichaiIncomeDaily + money);

                    updateWrapper.set("team_product_income", teamproductIncome_new);
                    updateWrapper.set("withdrawal_balance", balance_new);
                    updateWrapper.set("lichai_income", licaiIncome_new);
                    updateWrapper.set("lichai_income_daily", lichaiIncomeDaily_new);
                } else if (type == IncomeConstant.PRODUCT_SHARE) {

                    double teamproductIncome = userInfoEntity.getTeamProductIncome().doubleValue();
                    int shareIncome = userInfoEntity.getShareIncome();
                    int shareIncomeDaily = userInfoEntity.getShareIncomeDaily();
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double teamproductIncome_new = CalculationUtils.add(String.valueOf(teamproductIncome), String.valueOf(money));
                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));
                    int shareIncome_new = (int) (shareIncome + money);
                    int shareIncomeDaily_new = (int) (shareIncomeDaily + money);

                    updateWrapper.set("team_product_income", teamproductIncome_new);
                    updateWrapper.set("withdrawal_balance", balance_new);
                    updateWrapper.set("lichai_income", shareIncome_new);
                    updateWrapper.set("lichai_income_daily", shareIncomeDaily_new);
                } else if (type == IncomeConstant.PROMOTION) {

                    double productincome = userInfoEntity.getTeamProductIncome().doubleValue();
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double productincome_new = CalculationUtils.add(String.valueOf(productincome), String.valueOf(money));
                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));


                    updateWrapper.set("team_product_income", productincome_new);
                    updateWrapper.set("withdrawal_balance", balance_new);

                }

                baseMapper.update(null, updateWrapper);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }


    @Override
    public void updateUserFudaiIncome(int id, int money) {

        RLock lock = redissonClient.getLock("lock_fudai_income" + id);
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                UserInfoEntity userInfoEntity = baseMapper.selectById(id);
                int accumulate = userInfoEntity.getFudaiIncome();
                int increaseDaily = userInfoEntity.getFudaiIncomeDaily();
                increaseDaily += money;
                accumulate += money;
                UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", id) // 设置更新条件，这里是用户ID等于userId
                        .set("fudai_income", accumulate)
                        .set("fudai_income_daily", increaseDaily);
                baseMapper.update(null, updateWrapper);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }
//    invatetion_active_count

    @Override
    public void updateUserFudaiActiveCount(int id, int count) {
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */

        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int activeCount = userInfoEntity.getInvatetionActiveCount();
        activeCount += count;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("invatetion_active_count", activeCount);
        if (activeCount == 50)
            updateWrapper.set("member_level", "铜牌团长");
        else if (activeCount == 200)
            updateWrapper.set("member_level", "银牌团长");
        else if (activeCount == 800)
            updateWrapper.set("member_level", "金牌团长");
        else if (activeCount == 3000)
            updateWrapper.set("member_level", "尊耀团长");
        baseMapper.update(null, updateWrapper);

    }

    @Override
    public void updateUserShareCount(int id, int count) {
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */

        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int sharecount = userInfoEntity.getShareCount();
        sharecount += count;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("share_count", sharecount);
        baseMapper.update(null, updateWrapper);

    }

    @Override
    public void updateUserLicaiCount(int id, int count) {
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */

        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int licaicount = userInfoEntity.getLichaiCount();
        licaicount += count;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("lichai_count", licaicount);
        baseMapper.update(null, updateWrapper);

    }
}
