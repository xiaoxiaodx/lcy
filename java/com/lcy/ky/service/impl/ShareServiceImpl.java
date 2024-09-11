package com.lcy.ky.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.entity.ShareEntity;
import com.lcy.ky.entity.UserJbjEntity;
import com.lcy.ky.entity.UserShareEntity;
import com.lcy.ky.mapper.ShareMapper;
import com.lcy.ky.pay.QieziPayResEntity;
import com.lcy.ky.rabbitmq.UserIpoMsg;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.ShareService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcy.ky.service.UserShareService;
import com.lcy.ky.utils.TimeZoneUtil;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.lcy.ky.rabbitmq.RabbitmqListen.*;

/**
 * <p>
 * 产品:股份	 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Service
public class ShareServiceImpl extends ServiceImpl<ShareMapper, ShareEntity> implements ShareService {

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Override
    public ResponseInfo purchaseShare(Integer userid, Integer shareId, BigDecimal price, ShareEntity shareEntity) {

        if(shareEntity == null) {
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("id",shareId);
            shareEntity = baseMapper.selectOne(queryWrapper);
        }

        if(shareEntity==null){

            return ResponseInfo.fail("找不到该产品");
        }
        UserShareEntity userShareEntity = new UserShareEntity();
        userShareEntity.setShareId(shareId);
        userShareEntity.setUserId(userid);
        userShareEntity.setPurchaseStatus((byte) 1);
        userShareEntity.setPrice(price);
        userShareEntity.setPurchaseTime(TimeZoneUtil.now());
        userShareEntity.setShareName("原始股:"+shareEntity.getInitialShareCount());

        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, userShareEntity);

        //产生的ipo
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_IpoIncomeRouteKey, new UserIpoMsg(userid, shareEntity.getIpoCount(),shareEntity.getInitialShareCount()));

        return ResponseInfo.success(new QieziPayResEntity(""));
    }


}
