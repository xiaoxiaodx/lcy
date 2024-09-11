package com.lcy.ky.redis;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

import static com.lcy.ky.redis.RedisConstant.User_Pay_Expire;

@Service
public class RedisPayExpire {


    @Autowired
    RedisUtils redisUtils;



    public void setPayExpire(Integer qieziPayId/*ky_user_qiezi_pay 表id*/){
        String key = User_Pay_Expire+qieziPayId;
        redisUtils.setObject(key,null,5, TimeUnit.MINUTES);
    }
}
