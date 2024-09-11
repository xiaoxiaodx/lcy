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
import com.lcy.ky.service.ProductCycleRewardRuleService;
import com.lcy.ky.service.ProductService;
import com.lcy.ky.service.UserProductService;
import com.lcy.ky.service.UserQieziPayService;
import com.lcy.ky.utils.AccessLimit;
import com.lcy.ky.utils.TimeZoneUtil;
import com.lcy.ky.valid.ValidtorGroup;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.redisson.RedissonLock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.lcy.ky.rabbitmq.RabbitmqListen.Rabbit_CashSettlementRouteKey;
import static com.lcy.ky.rabbitmq.RabbitmqListen.Rabbit_ExchangeName;


/**
 * <p>
 * xny 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@RestController
@RequestMapping("/product")
@Api(tags = "产品")
public class ProductController {

    @Autowired
    ProductService productService;

    @Autowired
    ProductCycleRewardRuleService ruleService;

    @Autowired
    RedisUserinfo redisUserinfo;
    @Autowired
    RedisPayExpire redisPayExpire;
    @Autowired
    MyRedissonLock mRedissonLock;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    UserQieziPayService qieziPayService;

    @Autowired
    QieziPay qieziPay;

    @Autowired
    UserProductService userProductService;

    @PostMapping("/newEnergylist")
    @ApiOperation("新能源列表")
    public ResponseInfo<List<ProductEntity>> newEnergylist() {
        return ResponseInfo.success(productService.list(Wrappers.<ProductEntity>query().eq("type", 1).orderByAsc("price")));
    }

    @PostMapping("/villageList")
    @ApiOperation("村网建设列表")
    public ResponseInfo<List<ProductEntity>> villageList() {

        List<ProductEntity> productEntities = productService.list(Wrappers.<ProductEntity>query().eq("type", 2).orderByAsc("price"));
        List<ProductCycleRewardRuleEntity> rules = ruleService.list();

        List<ProductEntity> res = productEntities.stream().map(item -> {
            List<ProductCycleRewardRuleEntity> rulesres = rules.stream().filter(item1 ->
                    item1.getProductId().intValue() == item.getId().intValue()
            ).collect(Collectors.toList());

            if(rulesres != null && rulesres.size()>0)
                item.setRules(rulesres);
            return item;
        }).collect(Collectors.toList());

        return ResponseInfo.success(res);
    }

    @GetMapping("/productRule")
    @ApiOperation("产品奖励规则(村网建设才有)")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "产品", name = "productId", dataType = "Integer", paramType = "query", required = true)})
    public ResponseInfo<List<ProductCycleRewardRuleEntity>> productRule(@RequestParam("productId") Integer productId) {

        return ResponseInfo.success(ruleService.list(Wrappers.<ProductCycleRewardRuleEntity>query().eq("product_id", productId).orderByAsc("cycle_index")));
    }

    @PostMapping("/purchase")
    @ApiOperation("购买产品,前端控制访问速度")
    @AccessLimit(apiCycle = 5)
    public ResponseInfo purchase(HttpServletRequest request,@Validated(ValidtorGroup.purchase.class) @RequestBody ProductEntity product) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        BigDecimal price = product.getPrice();
        String wayCode = product.getPayType();

        UserProductEntity userProductEntity = new UserProductEntity();
        userProductEntity.setProductId(product.getId());
        userProductEntity.setUserId(loginusr.getId());

        userProductEntity.setPrice(price);
        userProductEntity.setPurchaseTime(TimeZoneUtil.now());
        userProductEntity.setProductName(product.getName());

        if (wayCode.compareTo("ye") == 0) {

            int status = mRedissonLock.payUserCash(loginusr.getId(), price);

            if (status == 1) return ResponseInfo.fail("余额不足");
            if (status == -1) return ResponseInfo.fail("网络繁忙");

            userProductEntity.setPurchaseStatus((byte) 2);
            userProductService.save(userProductEntity);

            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, userProductEntity);

            return ResponseInfo.success(new QieziPayResEntity(""));

        } else {

            userProductEntity.setPurchaseStatus((byte) 1);
            userProductService.save(userProductEntity);
            return qieziPay.pay(loginusr.getId(), loginusr.getName(), loginusr.getPhone(), price.intValue(), wayCode,
                    UserQieziPayEntity.TransactionType_Product,
                    UserCostMsg.Cost_Type_Product,
                    product.getId(),
                    userProductEntity.getId(),
                    product.getName());

        }
    }
}
