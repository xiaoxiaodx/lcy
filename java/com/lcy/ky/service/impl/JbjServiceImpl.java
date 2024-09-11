package com.lcy.ky.service.impl;

import com.lcy.ky.config.MyLogger;
import com.lcy.ky.entity.JbjEntity;
import com.lcy.ky.entity.UserJbjIncomeEntity;
import com.lcy.ky.mapper.JbjMapper;
import com.lcy.ky.pay.QieziPayResEntity;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.JbjService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcy.ky.service.UserJbjIncomeService;
import com.lcy.ky.utils.TimeZoneUtil;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
public class JbjServiceImpl extends ServiceImpl<JbjMapper, JbjEntity> implements JbjService {

//    @Autowired
//    UserJbjIncomeService jbjIncomeService;
//
//    @Autowired
//    RabbitTemplate rabbitTemplate;

//    @Override
//    public ResponseInfo pay(Integer userid, Integer jbjId, BigDecimal price) {
//
//        UserJbjIncomeEntity userJbjIncome = new UserJbjIncomeEntity();
//        userJbjIncome.setUserId(userid);
//        userJbjIncome.setIncomeTime(TimeZoneUtil.now());
//        userJbjIncome.setJbjId(jbjId);
//        userJbjIncome.setIncome(price.negate());
//        jbjIncomeService.save(userJbjIncome);
//
//        MyLogger.payLogger().info("健宝家缴费成功");
//
//        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, userJbjIncome);
//
//        return ResponseInfo.success(new QieziPayResEntity(""));
//    }
}
