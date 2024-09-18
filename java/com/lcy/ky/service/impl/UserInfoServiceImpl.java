package com.lcy.ky.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.mapper.UserInfoMapper;
import com.lcy.ky.service.UserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcy.ky.utils.CalculationUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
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
    UserInfoMapper userInfoMapper;

    @Autowired
    RedissonClient redissonClient;

//    @Override
//    public int batchUpdateIpo(List<UserInfoEntity> list) {
//        return userInfoMapper.batchUpdateIpo(list);
//    }
//
//    @Override
//    public int batchUpdateJbjNextIncomeTime(List<UserInfoEntity> list) {
//        return userInfoMapper.batchUpdateJbjNextIncomeTime(list);
//    }
//
//    @Override
//    public int batchUpdateCash(List<UserInfoEntity> list) {
//        return userInfoMapper.batchUpdateCash(list);
//    }
//
//
//    @Override
//    public int batchUpdateJxbIncome(List<UserInfoEntity> list) {
//        return userInfoMapper.batchUpdateJxbIncome(list);
//    }
//
//    @Override
//    public int batchUpdateAchievement(List<UserInfoEntity> list) {
//        return userInfoMapper.batchUpdateAchievement(list);
//    }
//
//
//    @Override
//    public List<UserInfoEntity> batchSelectByParenId(List<Integer> ids) {
//        return userInfoMapper.batchSelectByParenId(ids);
//    }
    public UserInfoEntity getUserWithdrawalBalance(int id){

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
    public void updateUserWithdrawalBalance(int id, double money) {

        RLock lock = redissonClient.getLock("lock_withdrawal_balance" + id);
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                UserInfoEntity userInfoEntity = baseMapper.selectById(id);
                double balance = userInfoEntity.getWithdrawalBalance().doubleValue();
                if (money > 0)
                    balance = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));
                else
                    balance = CalculationUtils.sub(String.valueOf(balance), String.valueOf(money));
                UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", id) // 设置更新条件，这里是用户ID等于userId
                        .set("withdrawal_balance", balance); // 设置要更新的字段email为newEmail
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
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */

        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int accumulate = userInfoEntity.getFudaiAccumulate();
        int increaseDaily = userInfoEntity.getFudaiIncreaseDaily();
        increaseDaily += money;
        accumulate += money;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id) // 设置更新条件，这里是用户ID等于userId
                .set("fudai_accumulate", accumulate)
                .set("fudai_increase_daily", increaseDaily);
        baseMapper.update(null, updateWrapper);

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
