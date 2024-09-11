package com.lcy.ky.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.entity.*;
import com.lcy.ky.entity.log.Qiezi;
import com.lcy.ky.pay.QieziPayParEntity;
import com.lcy.ky.rabbitmq.UserCashIncomeMsg;
import com.lcy.ky.rabbitmq.UserCostMsg;
import com.lcy.ky.rabbitmq.UserIpoMsg;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.CardService;
import com.lcy.ky.service.ProductService;
import com.lcy.ky.service.ShareService;
import com.lcy.ky.service.UserQieziPayService;
import com.lcy.ky.utils.TimeZoneUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.sql.Wrapper;
import java.time.LocalDateTime;

import static com.lcy.ky.rabbitmq.RabbitmqListen.*;
import static com.lcy.ky.rabbitmq.UserCashIncomeMsg.*;

@RestController
@Api(tags = "茄子支付")
public class PayController {


    Logger logger = LoggerFactory.getLogger(Qiezi.class);

    @Autowired
    UserQieziPayService qieziPayService;

    @Autowired
    MyRedissonLock redissonLock;

    @Autowired
    CardService cardService;
    @Autowired
    ProductService productService;
    @Autowired
    ShareService shareService;
    @Autowired
    RabbitTemplate rabbitTemplate;

    @GetMapping("/pay_res")
    @ApiOperation("支付回调入口/充值回调")
    public String pay_res(
            @RequestParam("mchName") String mchName,
            @RequestParam("tradeNo") String tradeNo,    //渠道订单号，平台的
            @RequestParam("amount") String amount,
            @RequestParam("outTradeNo") String outTradeNo,//商户订单ID,自己的订单号
            @RequestParam("sign") String sign,
            @RequestParam("tradeStatus") String tradeStatus) {

        String[] strarr = outTradeNo.split("_");

        String usrid = strarr[3];

        logger.info("------>>>>>>支付回调  mchName:" + mchName + " tradeNo:" + tradeNo + " amount:" + amount
                + " outTradeNo:" + outTradeNo + " tradeStatus:" + tradeStatus + " sign:" + sign + " user_id:" + usrid);

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("appOrderNo", outTradeNo);
//        queryWrapper.eq("money", amount/100);
        queryWrapper.eq("status", 1);
        queryWrapper.eq("user_id", usrid);

        UserQieziPayEntity qieziPayEntity = qieziPayService.getOne(queryWrapper);

        if (qieziPayEntity == null) {
            logger.info("订单查询失败 或已处理过了");
            return "0000";
        }

        byte tstate = 0;
        String remark = "";
        if (tradeStatus.compareTo("SUCCESS") == 0) {
            tstate = 2;
            remark = "支付成功";
        } else if (tradeStatus.compareTo("WAIT") == 0) {//未支付
            tstate = 3;
            remark = "未支付";
        } else if (tradeStatus.compareTo("FAILURE") == 0) {//支付失败
            tstate = 4;
            remark = "支付失败";
        }

        qieziPayEntity.setOrderNo(tradeNo);
        qieziPayEntity.setStatus( tstate);
        qieziPayEntity.setRemark(remark);
        qieziPayService.saveOrUpdate(qieziPayEntity);

        //支付成功的都要去参与计算
        if (tstate == 2) {

            int ppt = qieziPayEntity.getPurchaseProductType();

            if (ppt == UserCostMsg.Cost_Type_Recharge) {

                BigDecimal yuan = qieziPayEntity.getMoney();
                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashIncomeRouteKey,
                        new UserCashIncomeMsg(Cash_Income_Type_Recharge, yuan, qieziPayEntity.getUserId()));

            } else if (ppt == UserCostMsg.Cost_Type_Product) {

                UserProductEntity entity = new UserProductEntity();
                entity.setProductId(qieziPayEntity.getPurchaseProductId());
                entity.setUserId(qieziPayEntity.getUserId());
                entity.setPurchaseStatus(tstate);
                entity.setPrice(qieziPayEntity.getMoney());
                entity.setPurchaseTime(TimeZoneUtil.now());
                entity.setProductName(qieziPayEntity.getPurchaseProductName());
                entity.setId(qieziPayEntity.getUserProductId());

                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, entity);

            } else if (ppt == UserCostMsg.Cost_Type_Share) {
                UserShareEntity entity = new UserShareEntity();
                entity.setShareId(qieziPayEntity.getPurchaseProductId());
                entity.setUserId(qieziPayEntity.getUserId());
                entity.setPurchaseStatus(tstate);
                entity.setPrice(qieziPayEntity.getMoney());
                entity.setPurchaseTime(TimeZoneUtil.now());
                entity.setShareName(qieziPayEntity.getPurchaseProductName());
                entity.setId(qieziPayEntity.getUserProductId());

                //
                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, entity);
                //产生的ipo
                QueryWrapper qw=new QueryWrapper();
                qw.eq("id",qieziPayEntity.getPurchaseProductId());
                ShareEntity share = shareService.getOne(qw);
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_IpoIncomeRouteKey, new UserIpoMsg(
                        qieziPayEntity.getUserId(),
                        share.getIpoCount(), share.getInitialShareCount()));

            } else if (ppt == UserCostMsg.Cost_Type_Jbj) {
                UserJbjEntity entity = new UserJbjEntity();
                entity.setJbjId(qieziPayEntity.getPurchaseProductId());
                entity.setUserId(qieziPayEntity.getUserId());
                entity.setPurchaseStatus(tstate);
                entity.setPrice(qieziPayEntity.getMoney());
                entity.setPurchaseTime(TimeZoneUtil.now());
                entity.setId(qieziPayEntity.getUserProductId());
                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, entity);
            } else if (ppt == UserCostMsg.Cost_Type_Card) {
                UserCardEntity entity = new UserCardEntity();
                entity.setId(qieziPayEntity.getUserProductId());
                entity.setCardId(qieziPayEntity.getPurchaseProductId());
                entity.setUserId(qieziPayEntity.getUserId());
                entity.setPurchaseStatus(tstate);
                entity.setPrice(qieziPayEntity.getMoney());
                entity.setPurchaseTime(TimeZoneUtil.now());
                entity.setCardName(qieziPayEntity.getPurchaseProductName());
                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, entity);
            }

        }

        return "0000";
    }


    @PostMapping("/replacepay_res")
    @ApiOperation("代付回调入口")
    public String replacepay_res(
            @RequestParam("appOrderNo") String appOrderNo,
            @RequestParam("orderNo") String orderNo,
            @RequestParam("orderTime") String orderTime,
            @RequestParam("appId") String appId,
            @RequestParam("orderAmt") String orderAmt,
            @RequestParam("orderFee") String orderFee,
            @RequestParam("orderStatus") String orderStatus,
            @RequestParam("sign") String sign
    ) {


        String[] strarr = appOrderNo.split("_");


        logger.info("------>>>>>>代付回调  appOrderNo:" + appOrderNo + " orderNo:" + orderNo + " orderTime:" + orderTime
                + " appId:" + appId + " orderAmt:" + orderAmt + " orderAmt:" + orderAmt
                + " orderFee:" + orderFee + " orderFee:" + orderFee + " orderStatus:" + orderStatus
                + " sign:" + sign + " user_id:" + strarr[2]);

        //------>>>>>>代付回调  appOrderNo:ky_20240131181001_2 orderNo:QZ311810015151200728
        // orderTime:20240131181001 appId:20551061 orderAmt:200.00 orderAmt:200.00 orderFee:12.00 orderFee:12.00 orderStatus:02 sign:8225E57A984545BF7A2561EE4EC497B5


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("appOrderNo", appOrderNo);
        queryWrapper.eq("money", orderAmt);
        queryWrapper.eq("transaction_type", 2);
        queryWrapper.eq("user_id", strarr[2]);
        queryWrapper.eq("status", 1);

        UserQieziPayEntity qieziPayEntity = qieziPayService.getOne(queryWrapper);

        if (qieziPayEntity == null) {
            logger.info("代付订单查询失败");
            return "SUCCESS";
        }

        int tstate = 0;
        String remark = "";

        //00-待审核 01-出款中 02-出款成功 99-出款失败
        if (orderStatus.compareTo("00") == 0) {
            remark = "待审核";
        } else if (orderStatus.compareTo("01") == 0) {
            remark = "出款中";
            tstate = 1;
        } else if (orderStatus.compareTo("02") == 0) {
            remark = "提现成功";
            tstate = 2;
        } else if (orderStatus.compareTo("99") == 0) {
            remark = "提现失败";
            tstate = 4;
        }


        qieziPayEntity.setOrderNo(orderNo);
        qieziPayEntity.setStatus((byte) tstate);
        qieziPayEntity.setRemark(remark);
        qieziPayService.saveOrUpdate(qieziPayEntity);

        if (tstate == 2) {//提现成功

            //通知更新数据库就行了，redis现金在发起提现时就减了
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, qieziPayEntity);

        } else if (tstate == 4) {//提现失败的现金需要返回回去

            logger.info("提现失败 将消息发到rabbitmq中去恢复该笔金额" + orderAmt);
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashIncomeRouteKey,
                    new UserCashIncomeMsg(Cash_Income_Type_Withdrawal_Fail_Timeout,
                            qieziPayEntity.getMoney(), qieziPayEntity.getUserId()));

        }

        return "SUCCESS";
    }

}
