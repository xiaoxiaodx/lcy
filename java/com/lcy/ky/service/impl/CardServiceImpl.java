package com.lcy.ky.service.impl;

import com.lcy.ky.entity.CardEntity;
import com.lcy.ky.entity.UserCardEntity;
import com.lcy.ky.entity.UserJbjEntity;
import com.lcy.ky.mapper.CardMapper;
import com.lcy.ky.pay.QieziPayResEntity;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.CardService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcy.ky.utils.TimeZoneUtil;
import io.swagger.annotations.Api;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.lcy.ky.rabbitmq.RabbitmqListen.Rabbit_CashSettlementRouteKey;
import static com.lcy.ky.rabbitmq.RabbitmqListen.Rabbit_ExchangeName;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Service
public class CardServiceImpl extends ServiceImpl<CardMapper, CardEntity> implements CardService {

    @Autowired
    RabbitTemplate rabbitTemplate;



    public ResponseInfo purchaseCard(Integer userid, Integer cardId, BigDecimal price, String cardName) {


        UserCardEntity userCardEntity = new UserCardEntity();
        userCardEntity.setCardId(cardId);
        userCardEntity.setUserId(userid);
        userCardEntity.setPurchaseStatus((byte) 1);
        userCardEntity.setPrice(price);
        userCardEntity.setPurchaseTime(TimeZoneUtil.now());
        userCardEntity.setCardName(cardName);

        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, userCardEntity);


        return ResponseInfo.success(new QieziPayResEntity(""));
    }


}
