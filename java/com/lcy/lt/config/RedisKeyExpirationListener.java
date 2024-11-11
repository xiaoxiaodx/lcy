package com.lcy.lt.config;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.*;
import com.lcy.lt.entity.log.Qiezi;
import com.lcy.lt.service.*;
import com.lcy.lt.entity.TransactionRecordsEntity;
import com.lcy.lt.redis.RedisConstant;
import com.lcy.lt.service.TransactionRecordsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

@Component
public class RedisKeyExpirationListener extends KeyExpirationEventMessageListener {

    @Autowired
    TransactionRecordsService transactionRecordsService;

    Logger logger = LoggerFactory.getLogger(Qiezi.class);

    public RedisKeyExpirationListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = message.toString();
        // 在这里添加你的业务逻辑，比如清除相关数据或发送通知
        MyLogger.payExpireLogger().info("键过期：" + expiredKey);
        // 键 user_pay_expire_
        if (expiredKey.contains(RedisConstant.User_Pay_Expire)) {
            //获取支付id

            String[] contents = expiredKey.split("_");
            Integer payid = Integer.valueOf(contents[3]);//交易id

            logger.info("支付过期处理 过期键："+expiredKey + " 交易id:"+payid);
            TransactionRecordsEntity tr = transactionRecordsService.getById(payid);
            if (tr == null) {
                logger.warn("交易账单查询错误---- id:" + payid);
                return;
            }

            if (tr.getTransactionStatus() != 1) {
                logger.warn("已处理过的账单:" + payid);
                return;
            }

            UpdateWrapper<TransactionRecordsEntity> updateWrapper = new UpdateWrapper();
            updateWrapper.eq("id", payid)
                    .set("transaction_status", 5)
                    .set("remarks", "交易超时");

            transactionRecordsService.update(null,updateWrapper);

        }

    }

}
