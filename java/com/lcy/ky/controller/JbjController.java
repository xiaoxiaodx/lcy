package com.lcy.ky.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lcy.ky.config.MyLogger;
import com.lcy.ky.entity.*;
import com.lcy.ky.entity.http.DateRange;
import com.lcy.ky.pay.QieziPay;
import com.lcy.ky.pay.QieziPayResEntity;
import com.lcy.ky.rabbitmq.UserCostMsg;
import com.lcy.ky.redis.RedisPayExpire;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.JbjService;
import com.lcy.ky.service.UserJbjIncomeService;
import com.lcy.ky.service.UserJbjService;
import com.lcy.ky.service.UserQieziPayService;
import com.lcy.ky.utils.AccessLimit;
import com.lcy.ky.utils.TimeZoneUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
@RequestMapping("/jbj")
@Api(tags = "健宝家")
public class JbjController {

    @Autowired
    RedisUserinfo redisUserinfo;
    @Autowired
    RedisPayExpire redisPayExpire;
    @Autowired
    MyRedissonLock mRedissonLock;

    @Autowired
    UserJbjIncomeService jbjIncomeService;

    @Autowired
    UserJbjService userJbjService;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    QieziPay qieziPay;

    @Autowired
    UserQieziPayService qieziPayService;


    @Autowired
    JbjService jbjService;

    Logger logger = LoggerFactory.getLogger("");

    @PostMapping("/pay")
    @ApiOperation("缴费")
    @AccessLimit(apiCycle = 5)
    //"支付方式,微信(wx) 支付宝(zfb) 银行卡(yhk) 余额(ye)"
    @ApiImplicitParams({
            @ApiImplicitParam(value = "支付参数,微信(wx) 支付宝(zfb) 银行卡(yhk) 余额(ye)", name = "wayCode", dataType = "String", paramType = "query", required = true)
    })
    public synchronized ResponseInfo pay(HttpServletRequest request, @RequestParam("wayCode") String wayCode) {


        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.eq("user_id", loginusr.getId());
//        queryWrapper.eq("status", 2);
//        queryWrapper.eq("purchase_product_type",UserCostMsg.Cost_Type_Jbj);
//        UserQieziPayEntity qieziPayEntity = qieziPayService.getOne(queryWrapper);
//        if(qieziPayEntity != null)
//            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");

        JbjEntity jbjEntity = jbjService.getOne(Wrappers.<JbjEntity>query().eq("id", 1));

        List<UserJbjEntity> jbjPayEntities = userJbjService.list(Wrappers.<UserJbjEntity>query().eq("jbj_id", 1)
                .eq("purchase_status",2)
                .eq("user_id",loginusr.getId()));

        if (jbjPayEntities != null && jbjPayEntities.size() >= 3)
            return ResponseInfo.fail("已缴费过3次!");

        String logbase = "用户:" + loginusr.getName() + "-" + loginusr.getUsername() + " 健宝家缴费";

        MyLogger.payLogger().info(logbase);

        //第一次交
//        if (payrecord != null && payrecord.size() != 0 && payrecord.size() < 3) {//记录小于3条
//
//            //最近的天数
//            long nearestDays = 0;
//            //购买时间
//            LocalDateTime statT = payrecord.get(0).getIncomeTime();
//
//            //最小缴费时间,
//            LocalDateTime minT = statT.plusMonths(payrecord.size()).plusDays(1);
//
//
//            if (TimeZoneUtil.now().compareTo(minT) < 0) {
//                MyLogger.payLogger().info("缴费失败 最早缴费时间:" + minT.toLocalDate());
//                return ResponseInfo.fail("缴费失败,最早缴费时间:" + minT.toLocalDate());
//            }
//        }
        UserJbjEntity userJbjEntity = new UserJbjEntity();
        userJbjEntity.setJbjId(1);
        userJbjEntity.setUserId(loginusr.getId());

        userJbjEntity.setPrice(jbjEntity.getCyclePayment());
        userJbjEntity.setPurchaseTime(TimeZoneUtil.now());

        if (wayCode.compareTo("ye") == 0) {

            int status = mRedissonLock.payUserCash(loginusr.getId(), jbjEntity.getCyclePayment());

            if (status == 1) return ResponseInfo.fail("余额不足");
            if (status == -1) return ResponseInfo.fail("网络繁忙");

            userJbjEntity.setPurchaseStatus((byte) 2);
            userJbjService.save(userJbjEntity);

            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, userJbjEntity);


            return ResponseInfo.success(new QieziPayResEntity(""));
        } else {
            userJbjEntity.setPurchaseStatus((byte) 1);
            userJbjService.save(userJbjEntity);
            return qieziPay.pay(loginusr.getId(), loginusr.getName(), loginusr.getPhone(), jbjEntity.getCyclePayment().intValue(), wayCode,
                    UserQieziPayEntity.TransactionType_Product,
                    UserCostMsg.Cost_Type_Jbj,
                    jbjEntity.getId(),
                    userJbjEntity.getId(),
                    "健宝家");

        }
    }


    @PostMapping("/record")
    @ApiOperation("记录")
    public ResponseInfo<List<UserJbjIncomeEntity>> record(HttpServletRequest request) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        List<UserJbjIncomeEntity> record = jbjIncomeService.list(Wrappers.<UserJbjIncomeEntity>query()
                .eq("user_id", loginusr.getId()));

        return ResponseInfo.success(record);
    }


    @PostMapping("/nextPayCyc")
    @ApiOperation("下一个缴费周期")
    public ResponseInfo<DateRange> nextPayCyc(HttpServletRequest request) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        List<UserJbjIncomeEntity> payrecord = jbjIncomeService.list(Wrappers.<UserJbjIncomeEntity>query()
                .eq("user_id", loginusr.getId())
                .le("income", 0));

        LocalDateTime starT = null;
        LocalDateTime endT = null;

        if (payrecord == null || payrecord.size() == 0) {
            starT = TimeZoneUtil.now();
            endT = TimeZoneUtil.now().plusDays(30);
            return ResponseInfo.success(new DateRange(starT.toLocalDate(), endT.toLocalDate()));
        } else if (payrecord.size() < 3) {

            //购买时间
            LocalDateTime statT = payrecord.get(0).getIncomeTime();
            //最小缴费时间,
            LocalDateTime minT = statT.plusMonths(payrecord.size()).plusDays(1);
            LocalDateTime maxT = statT.plusMonths((payrecord.size() + 1));
            return ResponseInfo.success(new DateRange(minT.toLocalDate(), maxT.toLocalDate()));

        } else
            return ResponseInfo.fail("已缴费完成");

    }


    @PostMapping("/info")
    @ApiOperation("健宝家信息")
    public ResponseInfo<JbjEntity> info(HttpServletRequest request) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        QueryWrapper queryWrapper = new QueryWrapper();

        JbjEntity jbjEntity = jbjService.getOne(queryWrapper);
        return ResponseInfo.success(jbjEntity);
    }


}
