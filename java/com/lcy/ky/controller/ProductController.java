package com.lcy.ky.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lcy.ky.entity.*;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.ProductCycleRewardRuleService;
import com.lcy.ky.service.ProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.redisson.RedissonLock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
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
    MyRedissonLock mRedissonLock;

    @Autowired
    RabbitTemplate rabbitTemplate;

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
    public ResponseInfo purchase(HttpServletRequest request, @RequestBody ProductEntity product) {


        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        BigDecimal price = product.getPrice();

        int status = mRedissonLock.payUserCash(loginusr.getId(), price);

        if (status == 1) return ResponseInfo.fail("余额不足");
        if (status == -1) return ResponseInfo.fail("网络繁忙");


        UserProductEntity productEntity = new UserProductEntity();
        productEntity.setProductId(product.getId());
        productEntity.setUserId(loginusr.getId());
        productEntity.setPurchaseStatus((byte) 1);
        productEntity.setPrice(price);
        productEntity.setPurchaseTime(LocalDateTime.now());
        productEntity.setName(product.getName());
//      userCardService.saveOrUpdate(userCardEntity);


        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, productEntity);
        return ResponseInfo.success("已提交购买申请!");


    }


}
