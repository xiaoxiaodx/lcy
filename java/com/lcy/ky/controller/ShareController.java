package com.lcy.ky.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lcy.ky.entity.*;
import com.lcy.ky.rabbitmq.UserIpoMsg;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.ShareService;
import com.lcy.ky.service.UserShareService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.lcy.ky.rabbitmq.RabbitmqListen.*;


/**
 * <p>
 * 产品:股份	 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@RestController
@RequestMapping("/share")
@Api(tags = "原始股")
@Validated
public class ShareController {

    @Autowired
    ShareService shareService;

    @Autowired
    MyRedissonLock mRedissonLock;

    @Autowired
    RedisUserinfo redisUserinfo;


    @Autowired
    RabbitTemplate rabbitTemplate;


    @PostMapping("/list")
    @ApiOperation("列表")
    public ResponseInfo<List<ShareEntity>> list() {

        return ResponseInfo.success(shareService.list(Wrappers.<ShareEntity>query().orderByAsc("price")));
    }




    @PostMapping("/purchase")
    @ApiOperation("购买股份,前端控制访问速度")
    public ResponseInfo purchase(HttpServletRequest request, @RequestBody @Validated ShareEntity share) {


        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        BigDecimal price = share.getPrice();

        int status = mRedissonLock.payUserCash(loginusr.getId(), price);

        if (status == 1) return ResponseInfo.fail("余额不足");
        if (status == -1) return ResponseInfo.fail("网络繁忙");


        UserShareEntity shareEntity = new UserShareEntity();
        shareEntity.setShareId(share.getId());
        shareEntity.setUserId(loginusr.getId());
        shareEntity.setPurchaseStatus((byte) 1);
        shareEntity.setPrice(price);
        shareEntity.setPurchaseTime(LocalDateTime.now());
        shareEntity.setName("原始股-"+share.getInitialShareCount());
//      userCardService.saveOrUpdate(userCardEntity);


        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, shareEntity);


        //产生的ipo
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_IpoIncomeRouteKey, new UserIpoMsg(loginusr.getId(), share.getIpoCount(),share.getInitialShareCount()));

        return ResponseInfo.success("已提交购买申请!");


    }



}
