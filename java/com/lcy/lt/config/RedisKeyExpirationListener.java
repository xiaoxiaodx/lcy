package com.lcy.lt.config;

import com.lcy.lt.entity.log.Qiezi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

@Component
public class RedisKeyExpirationListener extends KeyExpirationEventMessageListener {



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


    }

}
