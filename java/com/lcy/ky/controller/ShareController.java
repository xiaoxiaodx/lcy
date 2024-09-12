//package com.lcy.ky.controller;
//
//import com.baomidou.mybatisplus.core.toolkit.Wrappers;
//import com.lcy.ky.entity.*;
//import com.lcy.ky.pay.QieziPay;
//import com.lcy.ky.pay.QieziPayResEntity;
//import com.lcy.ky.rabbitmq.UserCostMsg;
//import com.lcy.ky.rabbitmq.UserIpoMsg;
//import com.lcy.ky.redis.RedisPayExpire;
//import com.lcy.ky.redis.RedisUserinfo;
//import com.lcy.ky.redis.redisson.MyRedissonLock;
//import com.lcy.ky.response.ResponseInfo;
//import com.lcy.ky.service.UserQieziPayService;
//import com.lcy.ky.utils.AccessLimit;
//import com.lcy.ky.utils.TimeZoneUtil;
//import com.lcy.ky.valid.ValidtorGroup;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import javax.servlet.http.HttpServletRequest;
//import java.math.BigDecimal;
//import java.util.List;
//
//import static com.lcy.ky.rabbitmq.RabbitmqListen.*;
//
//
///**
// * <p>
// * 产品:股份	 前端控制器
// * </p>
// *
// * @author dmj
// * @since 2024-01-11
// */
//@RestController
//@RequestMapping("/share")
//@Api(tags = "原始股")
//@Validated
//public class ShareController {
//
//    @Autowired
//    ShareService shareService;
//
//    @Autowired
//    MyRedissonLock mRedissonLock;
//
//    @Autowired
//    RedisUserinfo redisUserinfo;
//    @Autowired
//    RedisPayExpire redisPayExpire;
//    @Autowired
//    RabbitTemplate rabbitTemplate;
//
//    @Autowired
//    QieziPay qieziPay;
//
//    @Autowired
//    UserQieziPayService qieziPayService;
//
//    @Autowired
//    UserShareService userShareService;
//
//    @PostMapping("/list")
//    @ApiOperation("列表")
//    public ResponseInfo<List<ShareEntity>> list() {
//        return ResponseInfo.success(shareService.list(Wrappers.<ShareEntity>query().orderByAsc("price")));
//    }
//
//
//    @PostMapping("/purchase")
//    @ApiOperation("购买股份,前端控制访问速度")
//    @AccessLimit(apiCycle = 5)
//    public ResponseInfo purchase(HttpServletRequest request, @RequestBody
//    @Validated(ValidtorGroup.purchase.class) ShareEntity share) {
//
//        String token = request.getHeader("token");
//
//        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
//
//        if (loginusr == null)
//            return ResponseInfo.fail("用户不存在");
////
////        QueryWrapper queryWrapper = new QueryWrapper();
////        queryWrapper.eq("user_id", loginusr.getId());
////        queryWrapper.eq("status", 2);
////        queryWrapper.eq("purchase_product_type", UserCostMsg.Cost_Type_Share);
////        UserQieziPayEntity qieziPayEntity = qieziPayService.getOne(queryWrapper);
////        if (qieziPayEntity != null)
////            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");
////
//
//        BigDecimal price = share.getPrice();
//        String wayCode = share.getPayType();
//
//        UserShareEntity userShareEntity = new UserShareEntity();
//        userShareEntity.setShareId(share.getId());
//        userShareEntity.setUserId(loginusr.getId());
//
//        userShareEntity.setPrice(price);
//        userShareEntity.setPurchaseTime(TimeZoneUtil.now());
//        userShareEntity.setShareName("原始股-" + share.getInitialShareCount());
//
//        if (wayCode.compareTo("ye") == 0) {
//
//            int status = mRedissonLock.payUserCash(loginusr.getId(), price);
//            if (status == 1) return ResponseInfo.fail("余额不足");
//            if (status == -1) return ResponseInfo.fail("网络繁忙");
//            userShareEntity.setPurchaseStatus((byte) 2);
//            userShareService.save(userShareEntity);
//
//
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, userShareEntity);
//
//            //产生的ipo
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_IpoIncomeRouteKey, new UserIpoMsg(loginusr.getId(),
//                    share.getIpoCount(),share.getInitialShareCount()));
//
//
//            return ResponseInfo.success(new QieziPayResEntity(""));
//        } else {
//            userShareEntity.setPurchaseStatus((byte) 1);
//            userShareService.save(userShareEntity);
//            return qieziPay.pay(loginusr.getId(), loginusr.getName(), loginusr.getPhone(), price.intValue(), wayCode,
//                    UserQieziPayEntity.TransactionType_Product,
//                    UserCostMsg.Cost_Type_Share,
//                    share.getId(),
//                    userShareEntity.getId(),
//                    "原始股:" + share.getInitialShareCount());
//        }
//
//    }
//
//
//}
