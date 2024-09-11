package com.lcy.ky.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.entity.*;
import com.lcy.ky.service.*;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

import static com.lcy.ky.rabbitmq.UserCostMsg.*;

@Component
public class RedisKeyExpirationListener extends KeyExpirationEventMessageListener {

    @Autowired
    UserQieziPayService qieziPayService;
    @Autowired
    UserProductService userProductService;
    @Autowired
    UserJbjService userJbjService;
    @Autowired
    UserCardService userCardService;
    @Autowired
    UserShareService userShareService;

    public RedisKeyExpirationListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = message.toString();
        // 在这里添加你的业务逻辑，比如清除相关数据或发送通知
        MyLogger.payExpireLogger().info("键过期：" + expiredKey);

        if (expiredKey.contains("user_pay_expire_")) {
            //获取支付id

            String[] contents = expiredKey.split("_");
            Integer payid = Integer.valueOf(contents[3]);

            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("id", payid);
            UserQieziPayEntity qieziPay = qieziPayService.getOne(queryWrapper);
            if (qieziPay == null) {
                MyLogger.payLogger().warn("支付账单查询错误---- id:" + payid);
                return;
            }

            if(qieziPay.getStatus() != 1)
            {
                MyLogger.payLogger().warn("已处理过的账单:" + payid);
                return;
            }

            //更新茄子支付状态
            UserQieziPayEntity q = new UserQieziPayEntity();
            q.setId(payid);
            q.setStatus((byte) 3);
            q.setRemark("未处理");
            qieziPayService.updateById(q);

            Integer productType = qieziPay.getPurchaseProductType();
            Integer userProductId = qieziPay.getUserProductId();


            //更新用户产品购买状态
            switch (productType) {
                case Cost_Type_Recharge:
                    //不用动上边状态更改了
                    break;
                case Cost_Type_Share:

                    UserShareEntity shareEntity = new UserShareEntity();
                    shareEntity.setId(userProductId);
                    shareEntity.setPurchaseStatus((byte) 3);
                    userShareService.updateById(shareEntity);
                    break;
                case Cost_Type_Card:
                    UserCardEntity cardEntity = new UserCardEntity();
                    cardEntity.setId(userProductId);
                    cardEntity.setPurchaseStatus((byte) 3);
                    userCardService.updateById(cardEntity);
                    break;
                case Cost_Type_Jbj:
                    UserJbjEntity jbjEntity = new UserJbjEntity();
                    jbjEntity.setId(userProductId);
                    jbjEntity.setPurchaseStatus((byte) 3);
                    userJbjService.updateById(jbjEntity);
                    break;
                case Cost_Type_Product:
                    UserProductEntity productEntity = new UserProductEntity();
                    productEntity.setId(userProductId);
                    productEntity.setPurchaseStatus((byte) 3);
                    userProductService.updateById(productEntity);
                    break;
            }

        }

    }
}