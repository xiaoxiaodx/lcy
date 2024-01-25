package com.lcy.ky.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lcy.ky.entity.*;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.CardCycleRewardRuleService;
import com.lcy.ky.service.CardService;
import com.lcy.ky.service.UserCardService;
import com.lcy.ky.utils.AccessLimit;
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
    UserCardService userCardService;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    MyRedissonLock mRedissonLock;

    @PostMapping("/add")
    @ApiOperation("添加卡")
    public ResponseInfo add(HttpServletRequest request,@Validated(ValidtorGroup.insert.class) @RequestBody CardEntity cardEntity) {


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

    @PostMapping("/cardRule")
    @ApiOperation("卡奖励规则")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "卡id", name = "cardId", dataType = "Integer", paramType = "query", required = true)})

    public ResponseInfo<List<CardCycleRewardRuleEntity>> cardRule(@RequestParam("cardId") Integer cardId) {

        return ResponseInfo.success(cardRuleService.list(Wrappers.<CardCycleRewardRuleEntity>query().eq("card_id", cardId).orderByAsc("cycle_index")));
    }

    @PostMapping("/purchase")
    @ApiOperation("购买卡,前端控制访问速度")
    public ResponseInfo purchase(HttpServletRequest request, @RequestBody CardEntity cardEntity) {


        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        BigDecimal price = cardEntity.getPrice();

        int status = mRedissonLock.payUserCash(loginusr.getId(), price);

        if (status == 1) return ResponseInfo.fail("余额不足");
        if (status == -1) return ResponseInfo.fail("网络繁忙");


        UserCardEntity userCardEntity = new UserCardEntity();
        userCardEntity.setCardId(cardEntity.getId());
        userCardEntity.setUserId(loginusr.getId());
        userCardEntity.setPurchaseStatus((byte) 1);
        userCardEntity.setPrice(price);
        userCardEntity.setPurchaseTime(LocalDateTime.now());
        userCardEntity.setName(cardEntity.getName());

//        userCardService.saveOrUpdate(userCardEntity);


        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, userCardEntity);
        return ResponseInfo.success("已提交购买申请!");
    }


}
