package com.lcy.ky.service.schedule;


import com.lcy.ky.entity.*;
import com.lcy.ky.utils.TimeZoneUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static com.lcy.ky.rabbitmq.RabbitmqListen.*;

@Component
public class CycleIncomeSettlement {


    Logger logger = LoggerFactory.getLogger(this.getClass());


    DateTimeFormatter df_time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Autowired
    RabbitTemplate rabbitTemplate;
//
//    /**
//     * 用户产品收益
//     *
//     * @param incomeUserProduct         产生收益的产品
//     * @param userProductIncomeEntities 产品收益记录
//     */
//
//    void productIncome(UserInfoEntity userInfoEntity, List<UserProductEntity> incomeUserProduct, List<UserProductIncomeEntity> userProductIncomeEntities) {
//
//        LocalDateTime curTime = TimeZoneUtil.now();
//
//        String logbase = "产品收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
//                + "  当前时间:" + curTime.format(df_time);
//
//        //新产生的收益
//        BigDecimal newIncome = BigDecimal.valueOf(0);
//
//
//        List<UserProductEntity> pts = userInfoEntity.getProductList();
//
//        if (pts == null)
//            return;
//        for (int i = 0; i < pts.size(); i++) {
//
//            UserProductEntity userProductEntity = pts.get(i);
//            ProductEntity pt = userProductEntity.getProduct();
//
//            LocalDateTime purchaseTime = pts.get(i).getPurchaseTime();
//
//
//            UserProductIncomeEntity userProductIncome = new UserProductIncomeEntity();
//            userProductIncome.setUserProductId(userProductEntity.getId());
//            userProductIncome.setIncome(BigDecimal.valueOf(0));
//            if (pt.getType() == 1) {//到期返本,按天计算收益
//
//
//                double price = pt.getPrice().doubleValue();
//
//                double dailyrate = pt.getDailyRate().doubleValue();
//
//                long days = ChronoUnit.DAYS.between(purchaseTime.toLocalDate(), curTime.toLocalDate());
//
//                int returnCycle = pt.getReturnCycle();
//                logger.info(logbase + "   到期返本 --- 周期:" + returnCycle + " 距离天数:" + days);
//                //看结算时间来确认范围
//                if (days < returnCycle) {
//
//                    double dailyIncome = price * dailyrate;
//                    newIncome = newIncome.add(BigDecimal.valueOf(dailyIncome));
//
//                    userProductIncome.setIncome(BigDecimal.valueOf(dailyIncome));
//
//                    logger.info("日收益:" + dailyIncome);
//
//                } else if (days == returnCycle) {//返本 + 收益
//
//
//                    double dailyIncome = price * dailyrate;
//
//                    BigDecimal productincome = pt.getPrice().add(BigDecimal.valueOf(dailyIncome));
//                    userProductIncome.setIncome(productincome);
//
//                    newIncome = newIncome.add(productincome);
//                    logger.info("返本:" + newIncome);
//                }
//
//            } else if (pt.getType() == 2) { //一直有奖励
//
//                List<ProductCycleRewardRuleEntity> rules = pt.getRules();
//                double income = 0;
//
//                long days = ChronoUnit.DAYS.between(purchaseTime.toLocalDate(), curTime.toLocalDate());
//
//                long cycle = pt.getCycle();
//
//                int cycleIndex = (int) (days / cycle);
//
//                logger.info(logbase + "   周期:" + cycle + "   周期索引:" + cycleIndex + "   距离购买时间天数:" + days);
//
//
//                //在周期范围内
//                if (rules.size() > cycleIndex) {
//
//                    BigDecimal dailyIncome = rules.get(cycleIndex).getDailyIncome();
//                    newIncome = newIncome.add(dailyIncome);
//
//                    userProductIncome.setIncome(dailyIncome);
//
//                    logger.info("永久分红-日收益:" + dailyIncome);
//                } else {//范围外
//
//                    BigDecimal dailyIncome = rules.get(rules.size() - 1).getDailyIncome();
//                    newIncome = newIncome.add(dailyIncome);
//
//                    userProductIncome.setIncome(dailyIncome);
//                    logger.info("永久分红-最终日收益:" + dailyIncome);
//                }
//
//            } else {
//
//                logger.warn(logbase + "  没有该类型产品 --- " + pt.getType());
//                continue;
//            }
//            //记录有收益的卡
//            incomeUserProduct.add(userProductEntity);
//
//            //收益记录
//            userProductIncomeEntities.add(userProductIncome);
//
//        }
//
//        if (newIncome.doubleValue() > 0) {
//
//
//            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
//            userJxbIncomeEntity.setUserId(userInfoEntity.getId());
//
//            userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
//            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_Product);
//            userJxbIncomeEntity.setIncome(newIncome);
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
//        }
//    }
//
//
//    /**
//     * 原始股收益
//     * initial share
//     */
//    void initialShareIncome(UserInfoEntity userInfoEntity, List<UserShareEntity> incomeUserShare) {
//
//        LocalDateTime curTime = TimeZoneUtil.now();
//        String logbase = "原始股收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
//                + "  当前时间:" + curTime.format(df_time);
//
//
//        logger.info(logbase);
//        List<UserShareEntity> shares = userInfoEntity.getShareList();
//
//        //当前收益，未进行收益的总收益
//
//        BigDecimal newIncome = BigDecimal.valueOf(0);
//
//
//        if (shares == null) return;
//
//        for (int i = 0; i < shares.size(); i++) {
//
//
//            UserShareEntity userShare = shares.get(i);
//
//            ShareEntity shareEntity = userShare.getShareEntity();
//
//            BigDecimal dailyIncome = shareEntity.getDailyDividends();
//
//            LocalDateTime preIncomeTime = userShare.getPreIncomeTime();
//
//            //距离上一次收益时间小于周期天数，则不处理
////            if (preIncomeTime != null) {
////                long daysFromIncomeTime = ChronoUnit.DAYS.between(preIncomeTime.toLocalDate(), curTime.toLocalDate());
////
////                if (daysFromIncomeTime < 1) {
////                    logger.warn(logbase + " 距离上次收益时间小于1天" + " 上一次时间:" + preIncomeTime.format(df_time) + " 距离上一次时长:" + daysFromIncomeTime);
////                    continue;
////                }
////            }
//
//            incomeUserShare.add(userShare);
//            newIncome = newIncome.add(dailyIncome);
//
//        }
//
//
//        if (newIncome.doubleValue() > 0) {
//            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
//            userJxbIncomeEntity.setUserId(userInfoEntity.getId());
//            userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
//            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_InitialShare);
//            userJxbIncomeEntity.setIncome(newIncome);
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
//        }
//
//    }
//
//
//    /**
//     * 卡收益
//     * care share
//     */
//    void cardIncome(UserInfoEntity userInfoEntity, List<UserCardEntity> incomeUserCard, List<UserCardIncomeEntity> cardIncomeEntities) {
//
//
//        List<UserCardEntity> cardList = userInfoEntity.getCardList();
//
//        BigDecimal newIncome = BigDecimal.valueOf(0);
//
//        LocalDateTime curTime = TimeZoneUtil.now();
//
//        String logbase = "卡收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
//                + "  当前时间:" + curTime.format(df_time);
//
//        if (cardList == null) return;
//
//        for (int i = 0; i < cardList.size(); i++) {
//
//            UserCardEntity userCard = cardList.get(i);
//
//            CardEntity card = userCard.getCardEntity();
//
//            List<CardCycleRewardRuleEntity> rules = userCard.getCardEntity().getRules();
//
//            //距离购卡时间过去了多少天
//            long days = ChronoUnit.DAYS.between(userCard.getPurchaseTime().toLocalDate(), curTime.toLocalDate());
//
//            //当天则忽略
//            if (days == 0) continue;
//
//            //一个周期的时间,默认7天
//            long cycleTime = card.getCycleTime();
//
//            LocalDateTime preIncomeTime = userCard.getPreIncomeTime();
//
//            /*降低复杂度 取消时间检测*/
//            //距离上一次收益时间小于周期天数，则不处理
////            if (preIncomeTime != null) {
////                long daysFromIncomeTime = ChronoUnit.DAYS.between(preIncomeTime.toLocalDate(), curTime.toLocalDate());
////
////                if (daysFromIncomeTime < cycleTime) {
////                    logger.warn(logbase + " 距离上次收益时间小于周期天数 >>> " + " 周期时长:" + cycleTime + " 距离上一次时长:" + daysFromIncomeTime);
////                    continue;
////                }
////            }
//
//
//            //没到指定周期不奖励
//            if ((days - 1) % cycleTime != 0) continue;
//            //第几个周期，从1起算，1代表第一个周期
//            int cycleIndex = (int) ((days - 1) / cycleTime);
//            logger.info(logbase + " 购买时间:" + userCard.getPurchaseTime().format(df_time) + " 周期时长:" + cycleTime + " 距离购买时长:" + days + "天" +
//                    " 计算索引:" + cycleIndex);
//            if (cycleIndex == 0) continue;
//            UserCardIncomeEntity userCardIncomeEntity = new UserCardIncomeEntity();
//            userCardIncomeEntity.setUserCardId(userCard.getId());
//            userCardIncomeEntity.setIncomeCycleIndex(cycleIndex);
//
//
//            if (cycleIndex > card.getCycleMaxCount())
//                continue;
//
//            CardCycleRewardRuleEntity rule = null;
//            //rules最后一个 代表最终周期奖励规则
//            if (cycleIndex <= rules.size()) {
//                rule = rules.get(cycleIndex - 1);
//                if (rule.getCycleIndex() != cycleIndex) {
//                    logger.warn(logbase + "\n周期索引计算异常---> 对应的周期索引:" + rule.getCycleIndex());
//                    continue;
//                }
//            }
//
//
//            //记录有收益的卡
//            incomeUserCard.add(userCard);
//            //收益记录
//            userCardIncomeEntity.setIncome(rule.getCycleIndexReward());
//            userCardIncomeEntity.setCardId(card.getId());
//            cardIncomeEntities.add(userCardIncomeEntity);
//
//            //累加收益
//            newIncome = newIncome.add(rule.getCycleIndexReward());
//        }
//
//
//        if (newIncome.doubleValue() > 0) {
//            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
//            userJxbIncomeEntity.setUserId(userInfoEntity.getId());
//            userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
//            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_Card);
//            userJxbIncomeEntity.setIncome(newIncome);
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
//        }
//
//    }
//
//    int balanceIncome(UserInfoEntity userInfoEntity) {
//
//        String logbase = "余额收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()+"-"
//                +userInfoEntity.getId()
//                + "  余额:" + userInfoEntity.getJxbBalance();
//        logger.info(logbase);
//        UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
//        userJxbIncomeEntity.setUserId(userInfoEntity.getId());
//        userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
//        userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_BalanceIncome);
//
//        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
//        return 0;
//    }


}
