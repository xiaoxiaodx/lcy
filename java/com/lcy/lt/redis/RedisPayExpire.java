package com.lcy.lt.redis;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RedisPayExpire {


    @Autowired
    RedisUtils redisUtils;

    public void setPayExpire(Integer qieziPayId/*ky_user_qiezi_pay 表id*/){

        String key = RedisConstant.User_Pay_Expire+qieziPayId;
        redisUtils.setObject(key,null,6, TimeUnit.MINUTES);

    }

//    public void setWithExpire(Integer qieziPayId/*ky_user_qiezi_pay 表id*/){
//        String key = RedisConstant.User_Pay_Expire+qieziPayId;
//        redisUtils.setObject(key,null,7, TimeUnit.MINUTES);
//    }

}
