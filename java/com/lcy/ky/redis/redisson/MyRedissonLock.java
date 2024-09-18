package com.lcy.ky.redis.redisson;

import com.lcy.ky.redis.RedisUserinfo;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@Component
public class MyRedissonLock {


    static final String Lock_Key_Cash = "lock_Cash_";

    static final int GET_LOCK_SUCC = 1;
    static final int GET_LOCK_FAIL = 2;

    @Resource
    RedissonClient redissonClient;

    @Autowired
    RedisUserinfo redisUserinfo;

//    public BigDecimal getUserCash(Integer userid) {
//
//        RLock lock = redissonClient.getLock("lock_Cash_" + userid);
//
//        BigDecimal result = null;
//        try {
//            if (lock.tryLock(2, TimeUnit.SECONDS)) {
//                result = redisUserinfo.getUserCash(String.valueOf(userid));
//            }
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        } finally {
//            lock.unlock();
//        }
//
//        return result;
//    }
//
//    public boolean setUserCash(Integer userid, BigDecimal cash) {
//
//        RLock lock = redissonClient.getLock("lock_Cash_" + userid);
//
//        boolean issucc = false;
//        try {
//            if (lock.tryLock(2, TimeUnit.SECONDS)) {
//                //如果没有才设置过来，有就用现成的，因为在团队收益时（现金收益）会去加载现金
//                if(redisUserinfo.getUserCash(String.valueOf(userid)) == null) {
//                    redisUserinfo.setUserCash(String.valueOf(userid), cash);
//                }
//                issucc = true;
//            }
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        } finally {
//            lock.unlock();
//        }
//        return issucc;
//    }

    /***
     * 现金支付
     * @param userid 用户id
     * @param cash 支付金额
     * @return -1 网络繁忙 0:成功 大于0表示余额不足
     */

//    public int payUserCash(Integer userid, BigDecimal cash) {
//
//
//        RLock lock = redissonClient.getLock("lock_Cash_" + userid);
//
//        int ret = 0;
//        try {
//            if (lock.tryLock(2, TimeUnit.SECONDS)) {
//
//                BigDecimal cashBalance = redisUserinfo.getUserCash(String.valueOf(userid));
//
//                if (cashBalance.compareTo(cash) > 0) {
//
//                    BigDecimal result = cashBalance.subtract(cash);
//
//                    redisUserinfo.setUserCash(String.valueOf(userid), result);
//
//                    ret = 0;
//                }else
//                    ret = 1;
//            } else
//                ret = -1;
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        } finally {
//            lock.unlock();
//        }
//        return ret;
//    }

//
//    public int inComeUserCash(Integer userid, BigDecimal cash) {
//
//
//        RLock lock = redissonClient.getLock("lock_Cash_" + userid);
//
//        int ret = 0;
//        try {
//            if (lock.tryLock(2, TimeUnit.SECONDS)) {
//
//                BigDecimal cashBalance = redisUserinfo.getUserCash(String.valueOf(userid));
//
//                if (cashBalance != null) {
//
//                    BigDecimal result = cashBalance.add(cash);
//
//                    redisUserinfo.setUserCash(String.valueOf(userid), result);
//
//                    ret = 0;
//
//                }
//            } else
//                ret = -1;
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        } finally {
//            lock.unlock();
//        }
//        return ret;
//    }
}
