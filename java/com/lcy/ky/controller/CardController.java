package com.lcy.ky.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lcy.ky.entity.*;
import com.lcy.ky.pay.QieziPay;
import com.lcy.ky.pay.QieziPayResEntity;
import com.lcy.ky.rabbitmq.UserCostMsg;
import com.lcy.ky.redis.RedisPayExpire;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.CardCycleRewardRuleService;
import com.lcy.ky.service.CardService;
import com.lcy.ky.service.UserCardService;
import com.lcy.ky.service.UserQieziPayService;
import com.lcy.ky.utils.AccessLimit;
import com.lcy.ky.utils.TimeZoneUtil;
import com.lcy.ky.valid.ValidtorGroup;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.models.auth.In;
import org.redisson.RedissonLock;
import org.redisson.api.RLock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.sql.Wrapper;
import java.time.LocalDateTime;
import java.util.List;

import static com.lcy.ky.rabbitmq.RabbitmqListen.*;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@RestController
@RequestMapping("/card")
@Api(tags = "卡接口")
@Validated
public class CardController {

    @Autowired
    CardService cardService;

    @Autowired
    CardCycleRewardRuleService cardRuleService;


    @Autowired
    RedisUserinfo redisUserinfo;

    @Autowired
    RedisPayExpire redisPayExpire;

    @Autowired
    UserCardService userCardService;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    MyRedissonLock mRedissonLock;

    @Autowired
    QieziPay qieziPay;

    @Autowired
    UserQieziPayService qieziPayService;

    @PostMapping("/add")
    @ApiOperation("添加卡")
    public ResponseInfo add(HttpServletRequest request, @Validated(ValidtorGroup.insert.class) @RequestBody CardEntity cardEntity) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        return ResponseInfo.success(cardService.save(cardEntity));
    }


    @PostMapping("/list")
    @ApiOperation("卡列表")
    public ResponseInfo<List<CardEntity>> list(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        return ResponseInfo.success(cardService.list(Wrappers.<CardEntity>query().orderByAsc("price")));
    }

    @GetMapping("/cardRule")
    @ApiOperation("卡奖励规则")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "卡id", name = "cardId", dataType = "Integer", paramType = "query", required = true)})
    public ResponseInfo<List<CardCycleRewardRuleEntity>> cardRule(@RequestParam("cardId") Integer cardId) {
        return ResponseInfo.success(cardRuleService.list(Wrappers.<CardCycleRewardRuleEntity>query().eq("card_id", cardId).orderByAsc("cycle_index")));
    }

    @PostMapping("/purchase")
    @ApiOperation("购买卡,前端控制访问速度")
    @AccessLimit(apiCycle = 5)
    @Transactional
    public ResponseInfo purchase(HttpServletRequest request, @RequestBody
    @Validated(ValidtorGroup.purchase.class) CardEntity cardEntity) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.eq("user_id", loginusr.getId());
//        queryWrapper.eq("status", 2);
//        queryWrapper.eq("purchase_product_type", UserCostMsg.Cost_Type_Card);
//        UserQieziPayEntity qieziPayEntity = qieziPayService.getOne(queryWrapper);
//        if (qieziPayEntity != null)
//            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");


        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("card_id", cardEntity.getId());
        queryWrapper.eq("purchase_status", 2);

        UserCardEntity userCardEntity = userCardService.getOne(queryWrapper);
        if (userCardEntity != null)
            return ResponseInfo.fail("只能购买一张卡");

        BigDecimal price = cardEntity.getPrice();
        String wayCode = cardEntity.getPayType();


        userCardEntity = new UserCardEntity();
        userCardEntity.setCardId(cardEntity.getId());
        userCardEntity.setUserId(loginusr.getId());
        userCardEntity.setPrice(price);
        userCardEntity.setPurchaseTime(TimeZoneUtil.now());
        userCardEntity.setCardName(cardEntity.getName());


        if (wayCode.compareTo("ye") == 0) {

            int status = mRedissonLock.payUserCash(loginusr.getId(), price);

            if (status == 1) return ResponseInfo.fail("余额不足");
            if (status == -1) return ResponseInfo.fail("网络繁忙");
            userCardEntity.setPurchaseStatus((byte) 2);
            userCardService.save(userCardEntity);
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, userCardEntity);

            return ResponseInfo.success(new QieziPayResEntity(""));

        } else {

            userCardEntity.setPurchaseStatus((byte) 1);
            userCardService.save(userCardEntity);
            return qieziPay.pay(loginusr.getId(), loginusr.getName(), loginusr.getPhone(), price.intValue(), wayCode,
                    UserQieziPayEntity.TransactionType_Product,
                    UserCostMsg.Cost_Type_Card,
                    cardEntity.getId(),
                    userCardEntity.getId(),
                    cardEntity.getName());

        }
    }


}
