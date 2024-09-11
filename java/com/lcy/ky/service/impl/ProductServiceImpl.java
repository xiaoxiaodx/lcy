package com.lcy.ky.service.impl;

import com.lcy.ky.entity.ProductEntity;
import com.lcy.ky.entity.UserCardEntity;
import com.lcy.ky.entity.UserProductEntity;
import com.lcy.ky.mapper.ProductMapper;
import com.lcy.ky.pay.QieziPayResEntity;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.ProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcy.ky.utils.TimeZoneUtil;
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
 * xny 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductEntity> implements ProductService {

    @Autowired
    RabbitTemplate rabbitTemplate;


    public ResponseInfo purchaseProduct(Integer userid, Integer productId, BigDecimal price, String productName) {

        UserProductEntity productEntity = new UserProductEntity();
        productEntity.setProductId(productId);
        productEntity.setUserId(userid);
        productEntity.setPurchaseStatus((byte) 1);
        productEntity.setPrice(price);
        productEntity.setPurchaseTime(TimeZoneUtil.now());
        productEntity.setProductName(productName);


        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, productEntity);

        return ResponseInfo.success(new QieziPayResEntity(""));
    }

}
