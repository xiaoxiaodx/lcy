package com.lcy.lt.redis;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.lt.entity.RedisUserInfoEntity;
import com.lcy.lt.entity.UserInfoEntity;
import com.lcy.lt.service.UserInfoService;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.lcy.lt.redis.RedisConstant.*;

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

    @Autowired
    RedisTemplate redisTemplate;
    //
    Logger logger = LoggerFactory.getLogger(this.getClass());

    //登录时调用
    public UserInfoEntity getUserInfoEntity(String username) {

        UserInfoEntity userInfoEntity = (UserInfoEntity) redisUtils.getObject(username + Key_Userinfo);
        if (userInfoEntity == null) {
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("username", username);
            userInfoEntity = userInfoService.getOne(queryWrapper);
            if (userInfoEntity == null)
                return null;
        } else {
            //说明有已经有人登录了， 需要删除之前的
            deleteToken(userInfoEntity.getToken());
        }
        //1.在这里生成token 并保存
        String token = UUID.randomUUID().toString();
        //更新新的token
        userInfoEntity.setToken(token);
        redisUtils.setObject(username + Key_Userinfo, userInfoEntity);

        return userInfoEntity;
    }

    //非登录使用
    public UserInfoEntity getUserInfoEntity1(String username) {
        return (UserInfoEntity) redisUtils.getObject(username + Key_Userinfo);
    }

    //
    public void setUserInfoEntity(UserInfoEntity userInfoEntity) {
        redisUtils.setObject(userInfoEntity.getUsername() + Key_Userinfo, userInfoEntity);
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

        RedisUserInfoEntity redisUserInfo = (RedisUserInfoEntity) redisUtils.getObject(token + Key_Userinfo);
        return redisUserInfo;
    }

    //获取上一次累计的提现次数
    public int getPreWithdrawalCount(String userid) {


        Integer apiTokenCount = (Integer) redisTemplate.opsForValue().get(userid + Key_Withdrawal);
        if (apiTokenCount == null) {
            redisTemplate.opsForValue().set(userid + Key_Withdrawal, 1, 24, TimeUnit.HOURS);
            apiTokenCount= 0;
        } else {
            // 次数自增
            redisTemplate.opsForValue().increment(userid + Key_Withdrawal);
        }

        return apiTokenCount;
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

    public boolean isSign(String userid) {

        Integer i = (Integer) redisUtils.getObject(User_SIgn + userid);

        if (i == null) {
            redisUtils.setObject(User_SIgn + userid, 1, getTomorrowSeconds(new Date()), TimeUnit.SECONDS);
            return false;
        }
        return true;
    }


}
