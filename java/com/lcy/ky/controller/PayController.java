package com.lcy.ky.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.ky.entity.*;
import com.lcy.ky.entity.log.Qiezi;
import com.lcy.ky.rabbitmq.UserCashIncomeMsg;
import com.lcy.ky.rabbitmq.UserCostMsg;
import com.lcy.ky.rabbitmq.UserInfoChange;
import com.lcy.ky.rabbitmq.UserIpoMsg;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.service.*;
import com.lcy.ky.utils.CalculationUtils;
import com.lcy.ky.utils.TimeZoneUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

import static com.lcy.ky.rabbitmq.RabbitmqListen.*;
import static com.lcy.ky.rabbitmq.UserCashIncomeMsg.*;

@RestController
@Api(tags = "茄子支付")
public class PayController {


    Logger logger = LoggerFactory.getLogger(Qiezi.class);

//    @Autowired
//    UserQieziPayService qieziPayService;

    @Autowired
    MyRedissonLock redissonLock;

    @Autowired
    RabbitTemplate rabbitTemplate;
    @Autowired
    TransactionRecordsService transactionRecordsService;

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    FudaiService fudaiService;

    @Autowired
    LicaiService licaiService;

    @Autowired
    ShareholdingService shareholdingService;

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

        Integer usrid = Integer.valueOf(strarr[3]);

        logger.info("------>>>>>>支付回调  mchName:" + mchName + " tradeNo:" + tradeNo + " amount:" + amount
                + " outTradeNo:" + outTradeNo + " tradeStatus:" + tradeStatus + " sign:" + sign + " user_id:" + usrid);

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("appOrderNo", outTradeNo);
        queryWrapper.eq("tranaction_status", 1);
        queryWrapper.eq("user_id", usrid);

        TransactionRecordsEntity tr = transactionRecordsService.getOne(queryWrapper);
        if (tr == null) {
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

        tr.setOrderNo(tradeNo);
        tr.setTransactionStatus(tstate);
        tr.setRemarks(remark);

        UpdateWrapper<TransactionRecordsEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", tr.getId()) // 设置更新条件，这里是用户ID等于userId
                .set("tranaction_status", tstate)
                .set("orderNo", tradeNo)
                .set("remarks", remark);


        if (tstate == 2) {

            double transactionMoney = tr.getTransactionMoney().doubleValue();
            UserInfoEntity userInfoEntity = userInfoService.getById(usrid);
            FudaiEntity fudaiEntity = fudaiService.getById(1);
            ShareholdingEntity shareholdingEntity = shareholdingService.getById(1);
            //处理个人相关的数据
            processPuchaseFudaiSucc(userInfoEntity, tr);
            processPuchaseLicaiSucc(userInfoEntity, tr);
            processPuchaseShareSucc(userInfoEntity, tr);
            //推广收益
            Integer parentid = userInfoEntity.getParentId();
            if (parentid != null) {
                UserInfoEntity uparent = userInfoService.getById(parentid);
                processPromotion(uparent, tr, 1,
                        updateWrapper, fudaiEntity);
            }

        } else {
//            FudaiEntity fudaiEntity = fudaiService.getById(1);
//            ShareholdingEntity shareholdingEntity = shareholdingService.getById(1);
//            //恢复福袋库存
//            if (tr.getTransactionName().compareTo(fudaiEntity.getName()) == 0) {
//                fudaiService.updateInventory(1);
//            }else if(tr.getTransactionName().compareTo(shareholdingEntity.getName())==0){
//                //恢复股份库存 和 用户原始股数量
//                int pcoun = tr.getProductCount();
//                int share_per = shareholdingEntity.getShare();  //单份奖励的数量
//                shareholdingService.updateInventory(share_per*pcoun);
//                userInfoService.updateUserShare(usrid,share_per*pcoun);
//            }
        }

        //需要做完业务处理后，才能更新订单状态，因为购买产品的流程，受上一次订单状态的限制
        transactionRecordsService.update(null, updateWrapper);

        return "0000";
    }

    void processPuchaseFudaiSucc(UserInfoEntity userInfo, TransactionRecordsEntity tr) {
        FudaiEntity fudaiEntity = fudaiService.getById(1);
        String des = tr.getProductCount() + "份" + tr.getTransactionName();

        //更新用户持有数量
        UpdateWrapper<UserInfoEntity> user_updateWrapper = new UpdateWrapper<>();
        user_updateWrapper.eq("id", userInfo.getId())
                .set("fudai_count", 1)
                .set("invatetion_active_count", 1)//自己购买的为自己团队的第一个激活，不需要处理并发逻辑
                .set("fudai_increase_daily", fudaiEntity.getStartMoney())
                .set("fudai_accumulate", fudaiEntity.getStartMoney());//自己购买的收益为第一次，不需要处理并发
        userInfoService.update(user_updateWrapper);

        //更新福袋帮扶名额
        fudaiService.updateInventory(-1);

        //直推奖励
        if (userInfo.getParentId() != null) {
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_FudaiIncomeRouteKey,
                    new UserInfoChange(userInfo.getParentId(), des + " 新购直推 ", 1, fudaiEntity.getInviteReward()));

        }

        //计算推广

    }

    void processPuchaseLicaiSucc(UserInfoEntity userInfo, TransactionRecordsEntity tr) {

//        LicaiEntity licaiEntity = licaiService.getById(1);

        //理财份数统计
        userInfoService.updateUserLicaiCount(userInfo.getId(), tr.getProductCount());

    }

    void processPuchaseShareSucc(UserInfoEntity userInfo, TransactionRecordsEntity tr) {

        ShareholdingEntity shareholding = shareholdingService.getById(1);
        //购买数量
        int pcount = tr.getProductCount();

        //更新用户原始股数量
        userInfoService.updateUserShareCount(userInfo.getId(), pcount * shareholding.getShare());

        //更新原始股库存
        shareholdingService.updateInventory(-pcount);

        //计算推广

    }

    //处理推广
    void processPromotion(UserInfoEntity userEntity, TransactionRecordsEntity tr, int level,
                          UpdateWrapper<TransactionRecordsEntity> updateWrapper, FudaiEntity fudaiEntity) {

        if (userEntity == null) return;

        int usrid = userEntity.getId();

        double money = tr.getTransactionMoney().doubleValue();
        if (userEntity != null) {
            String des = tr.getProductCount() + "份" + tr.getTransactionName();
            double teamreward = 0;
            double promotionreward = 0;
            Integer userid = userEntity.getId();
            String name = userEntity.getName();
            //推荐奖励
            if (level > 0 && level < 4) {
                if (level == 1) {
                    promotionreward = CalculationUtils.mul(String.valueOf(money), String.valueOf(0.15));
                } else if (level == 2)
                    promotionreward = CalculationUtils.mul(String.valueOf(money), String.valueOf(0.03));
                else if (level == 3)
                    promotionreward = CalculationUtils.mul(String.valueOf(money), String.valueOf(0.01));

                updateWrapper.set("level" + level + "_user_id", userid);
                updateWrapper.set("level" + level + "_user_name", name);
                updateWrapper.set("level" + level + "_income", promotionreward);

                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_UserWithdrawalBalanceRouteKey,
                        new UserInfoChange(userid, des + " " + level + "级推广奖励", tr.getProductCount(), promotionreward));
            }

            //团队激活人数
            int activeCount = userEntity.getInvatetionActiveCount();
            if (activeCount < 50) {
            } else {

                if (activeCount >= 3000)
                    teamreward = CalculationUtils.mul(String.valueOf(money), String.valueOf(0.05));
                else if (activeCount >= 800)
                    teamreward = CalculationUtils.mul(String.valueOf(money), String.valueOf(0.03));
                else if (activeCount >= 200)
                    teamreward = CalculationUtils.mul(String.valueOf(money), String.valueOf(0.02));
                else if (activeCount >= 50)
                    teamreward = CalculationUtils.mul(String.valueOf(money), String.valueOf(0.01));

                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_UserWithdrawalBalanceRouteKey,
                        new UserInfoChange(userid, des + " " + level + "级推广奖励", 1, teamreward));
            }

            //福袋
            if (tr.getTransactionName().compareTo(fudaiEntity.getName()) == 0) {

                //激活福袋数量
                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_FudaiActiveCountRouteKey,
                        new UserInfoChange(usrid, des + " 团队福袋激活数量 ", 1, 0d));
            }

            Integer parentid = userEntity.getParentId();
            if (parentid != null) {
                UserInfoEntity uparent = userInfoService.getById(parentid);
                processPromotion(uparent, tr, level + 1,
                        updateWrapper, fudaiEntity);
            }
        }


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

        int userId = Integer.valueOf(strarr[2]);
        logger.info("------>>>>>>代付回调  appOrderNo:" + appOrderNo + " orderNo:" + orderNo + " orderTime:" + orderTime
                + " appId:" + appId + " orderAmt:" + orderAmt + " orderAmt:" + orderAmt
                + " orderFee:" + orderFee + " orderFee:" + orderFee + " orderStatus:" + orderStatus
                + " sign:" + sign + " user_id:" + userId);

        //------>>>>>>代付回调  appOrderNo:ky_20240131181001_2 orderNo:QZ311810015151200728
        // orderTime:20240131181001 appId:20551061 orderAmt:200.00 orderAmt:200.00 orderFee:12.00 orderFee:12.00 orderStatus:02 sign:8225E57A984545BF7A2561EE4EC497B5


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("appOrderNo", appOrderNo);
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("tranaction_status", 1);
        TransactionRecordsEntity tr = transactionRecordsService.getOne(queryWrapper);

        if (tr == null) {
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

        if (tstate == 4) {//提现失败的现金需要返回回去
            userInfoService.updateUserWithdrawalBalance(userId, Integer.valueOf(orderAmt));
        }

        UpdateWrapper<TransactionRecordsEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", tr.getId()) // 设置更新条件，这里是用户ID等于userId
                .set("tranaction_status", tstate)
                .set("orderNo", orderNo)
                .set("remarks", remark);
        transactionRecordsService.update(null, updateWrapper);
        return "SUCCESS";
    }


}
