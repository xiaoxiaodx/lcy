package com.lcy.ky.redis;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.entity.RedisUserInfoEntity;
import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.service.UserInfoService;
import io.swagger.models.auth.In;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.lcy.ky.redis.RedisConstant.*;

@Service
public class RedisUserinfo {


    @Autowired
    RedisUtils redisUtils;

//    @Autowired
//    MyRedissonLock myRedissonLock;
    @Autowired
    UserInfoService userInfoService;

    @Resource
    RedissonClient redissonClient;
    //
    Logger logger = LoggerFactory.getLogger(this.getClass());

    //登录时调用
    public UserInfoEntity getUserInfoEntity(String username) {


        UserInfoEntity userInfoEntity = (UserInfoEntity) redisUtils.getObject(username  + Key_Userinfo);

        if (userInfoEntity == null) {
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("username", username);
            userInfoEntity = userInfoService.getOne(queryWrapper);
            if (userInfoEntity != null) {

//                redisUserInfoEntity = userInfoEntity2RedisUserInfoEntity(userInfoEntity);

                redisUtils.setObject(username  + Key_Userinfo, userInfoEntity);

                //将现金余额信息设置
                String useridstr = String.valueOf(userInfoEntity.getId());

                RLock lock = redissonClient.getLock("lock_Cash_" + useridstr);

                try {
                    if (lock.tryLock(2, TimeUnit.SECONDS)) {
                        //如果没有才设置过来，有就用现成的，因为在团队收益时（现金收益）会去加载现金
                        if(getUserCash(useridstr) == null) {
                            setUserCash(useridstr, userInfoEntity.getCashBalance());
                        }
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } finally {
                    lock.unlock();
                }


//                myRedissonLock.setUserCash(userInfoEntity.getId(),userInfoEntity.getCashBalance());
            }else
                return null;
        } else {

            //说有已经有人登录了， 需要删除之前的
            deleteToken(userInfoEntity.getToken());

        }
        //1.在这里生成token 并保存
        String token = UUID.randomUUID().toString();
        //更新新的token
        userInfoEntity.setToken(token);
        redisUtils.setObject(username  + Key_Userinfo, userInfoEntity);

        return userInfoEntity;
    }

    //
    public void setUserInfoEntity(UserInfoEntity userInfoEntity){
        redisUtils.setObject(userInfoEntity.getUsername()  + Key_Userinfo, userInfoEntity);
    }


    public UserInfoEntity getUserInfoEntity1(String username){
        return (UserInfoEntity) redisUtils.getObject(username  + Key_Userinfo);
    }

    RedisUserInfoEntity userInfoEntity2RedisUserInfoEntity(UserInfoEntity userInfo) {


        RedisUserInfoEntity redisUserInfoEntity = new RedisUserInfoEntity();
        redisUserInfoEntity.setMemberLevel(userInfo.getMemberLevel());
        redisUserInfoEntity.setId(userInfo.getId());
        redisUserInfoEntity.setName(userInfo.getName());
        redisUserInfoEntity.setPhone(userInfo.getPhone());
        redisUserInfoEntity.setRole(userInfo.getRole());
        redisUserInfoEntity.setUsername(userInfo.getUsername());
        redisUserInfoEntity.setPassword(userInfo.getPassword());
        redisUserInfoEntity.setBankCardNumber(userInfo.getBankCardNumber());
        redisUserInfoEntity.setToken(userInfo.getToken());

        return redisUserInfoEntity;
    }


    public void setTokenUser(UserInfoEntity userInfoEntity) {
        redisUtils.setObject(userInfoEntity.getToken() + Key_Userinfo, userInfoEntity2RedisUserInfoEntity(userInfoEntity), token_timeout, TimeUnit.MINUTES);
    }

    public RedisUserInfoEntity getTokenUser(String token) {

        RedisUserInfoEntity redisUserInfo = (RedisUserInfoEntity) redisUtils.getObject( token + Key_Userinfo);
        return redisUserInfo;
    }


    public Boolean getWithdrawalLock(String token) {

       boolean withdrawalLock =  redisUtils.hasKey(token+Key_Withdrawal);

       if(!withdrawalLock) {
           redisUtils.setObject(token + Key_Withdrawal,new Object(), 24, TimeUnit.HOURS);
       }

       return withdrawalLock;
    }



    public void deleteToken(String token) {

        redisUtils.delete(token + Key_Userinfo);
    }


    public void deleteUserinfo(String username) {

        redisUtils.delete(username + Key_Userinfo);
    }

    public void updateTokenExpire(String token) {

        redisUtils.expire(token + Key_Userinfo, token_timeout, TimeUnit.MINUTES);
    }


    public BigDecimal getUserCash(String userid) {

        Object userCash = redisUtils.getHashValue(User_Cash, userid);

        //如果获取不到则 说明该用户没登录 则需要从数据库加载过来
        if(userCash == null){

            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("id", userid);
            UserInfoEntity userInfoEntity = userInfoService.getOne(queryWrapper);

            setUserCash(String.valueOf(userInfoEntity.getId()),userInfoEntity.getCashBalance());
            return userInfoEntity.getCashBalance();
        }

        return new BigDecimal(userCash.toString());
    }

    public List<BigDecimal> getAllUserCash(List<String> ids) {


//        List<String> allcash = (List<String>) redisUtils.multiGetHashValue(User_Cash, ids);

        //这里需要一个个去确认redis中是否包含，因为团队奖励会涉及父级，如果他没有加载进来，则需要加载进来
        List<BigDecimal> allcash1 = new ArrayList<>();
        for (int i=0;i< ids.size();i++){

            String tid = ids.get(i);

//            BigDecimal cash = myRedissonLock.getUserCash(Integer.valueOf(tid));

            RLock lock = redissonClient.getLock("lock_Cash_" + tid);
            BigDecimal result = null;
            try {
                if (lock.tryLock(2, TimeUnit.SECONDS)) {
                    result = getUserCash(tid);
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } finally {
                lock.unlock();
            }

            allcash1.add(result);
        }


        return allcash1;
    }


    public void setUserCash(String userid, BigDecimal cash) {
        redisUtils.setHashValue(User_Cash, userid, cash.toString());
    }


    //java8方式
    public long getTomorrowSeconds(Date currentTime) {
        //从一个 Instant和区域ID获得 LocalDateTime实例
        LocalDateTime localDateTime = LocalDateTime.ofInstant(currentTime.toInstant(), ZoneId.systemDefault());
        //获取第第二天零点时刻的实例
        LocalDateTime toromorrowTime = LocalDateTime.ofInstant(currentTime.toInstant(), ZoneId.systemDefault())
                .plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        //ChronoUnit日期枚举类,between方法计算两个时间对象之间的时间量
        long seconds = ChronoUnit.SECONDS.between(localDateTime, toromorrowTime);
        return seconds;
    }

    public boolean isSign(String token) {

        Integer i = (Integer) redisUtils.getObject(User_SIgn + token);

        if (i == null) {
            redisUtils.setObject(User_SIgn + token, 1, getTomorrowSeconds(new Date()), TimeUnit.SECONDS);
            return false;
        }
        return true;
    }


}
