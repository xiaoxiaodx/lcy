package com.lcy.ky.service.schedule;


import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lcy.ky.entity.*;
import com.lcy.ky.rabbitmq.UserCashIncomeMsg;
import com.lcy.ky.service.JbjService;
import com.lcy.ky.service.UserJbjIncomeService;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import static com.lcy.ky.rabbitmq.RabbitmqListen.*;
import static com.lcy.ky.rabbitmq.UserCashIncomeMsg.Cash_Income_Type_Realease;

@Component
public class CycleIncomeSettlement {


    Logger logger = LoggerFactory.getLogger(this.getClass());


    DateTimeFormatter df_time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Autowired
    RabbitTemplate rabbitTemplate;

    /**
     * jbj分红 --- 当月随机某一天发放
     */
    void jbjIncome(UserInfoEntity userInfoEntity, JbjEntity jbjEntity, List<UserJbjIncomeEntity> jbjIncomeList,
                   List<UserJbjIncomeEntity> jbjIncomeRecord, List<UserInfoEntity> jbjIncomeUser) {



        //缴费次数
        List<UserJbjIncomeEntity> payList = jbjIncomeRecord.stream().filter(item -> item.getIncome().doubleValue() < 0
                && userInfoEntity.getId().intValue() == item.getUserId().intValue()).collect(Collectors.toList());
        int jbjPayCount = payList.size();


        //规定最低持续缴费次数
        int minLastsCount = jbjEntity.getLastsPaymentMinCount().intValue();

        //规定最大领取次数
        int maxObtainCount = jbjEntity.getCycleObtainMaxCount();

        if (jbjPayCount < minLastsCount) {
            logger.warn("\n缴费次数不足");
            return;
        }

        String logbase = "\njbj分红---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
                //+ "  上一次分红时间:" + (jbjNextIncomeTime == null ? "null" : jbjNextIncomeTime.format(df_time))
                + "  当前时间:" + TimeZoneUtil.now().format(df_time);

        logger.info(logbase);
        //缴费次数够了
        LocalDateTime jbjNextIncomeTime = userInfoEntity.getJbjNextIncomeTime();

        //为空代表第一次计算收益时间
        if (jbjNextIncomeTime == null) {

            //产生下一次随机时间赋值， 如果为0 则是今天奖励
//            Random random = new Random();
            //需要+1计算，因为今天买的需要明天开始计数天数
//            int nextdays = 5 + random.nextInt(26);

            LocalDateTime obtainTime = payList.get(jbjPayCount - 1).getIncomeTime();
            LocalDateTime nextTime = obtainTime.plusMonths(3);
            userInfoEntity.setJbjNextIncomeTime(nextTime);

            jbjNextIncomeTime = nextTime;
            //为1代表是购买的第二天分红，也就是今天，不需要记录，会到后边记录
//            if (nextdays > 1)
                jbjIncomeUser.add(userInfoEntity);//
        }else
        {
            logger.warn("---> 奖励领取完毕");
            return;
        }

//        long days = ChronoUnit.DAYS.between(jbjNextIncomeTime.toLocalDate(), TimeZoneUtil.now().toLocalDate());
//
//        if (days < 0) {
//            logger.warn("\n未到分红时间,分红时间--->" + jbjNextIncomeTime.format(df_time));
//            return;
//        }

        //领取次数
//        List<UserJbjIncomeEntity> obtainList = jbjIncomeRecord.stream().filter(item -> item.getIncome().doubleValue() > 0)
//                .collect(Collectors.toList());
//        if (obtainList.size() > 1) {
//            logger.warn("---> 奖励领取完毕");
//            return;
//        }

        //时间条件满足则 开始计算分红

        //缴费的最后一个时间认为是计算收益的起始时间
//        LocalDateTime obtainTime = payList.get(jbjPayCount - 1).getIncomeTime();
//
//        //领取次数就代表领了几次，也是从最后一次支付时间开始计算
//        int obtsize = obtainList == null ? 0 : obtainList.size();
//
//        //下一次
//        LocalDateTime nextObatinStartT = obtainTime.plusMonths(obtsize + 1);
//
//        //产生下一次随机时间
//        Random random = new Random();
//        int nextdays = 1 + random.nextInt(26);

//        LocalDateTime nextTime = jbjNextIncomeTime.plusMonths(3);

        UserJbjIncomeEntity jbjIncomeEntity = new UserJbjIncomeEntity();
        jbjIncomeEntity.setIncomeTime(TimeZoneUtil.now());
        jbjIncomeEntity.setUserId(userInfoEntity.getId());
        jbjIncomeEntity.setJbjId(jbjEntity.getId());
//        jbjIncomeEntity.setIncome(jbjEntity.getCycleObtain());
        jbjIncomeEntity.setIncome(BigDecimal.valueOf(456000));
        jbjIncomeList.add(jbjIncomeEntity);

        userInfoEntity.setJbjNextIncomeTime(jbjNextIncomeTime);

        jbjIncomeUser.add(userInfoEntity);
        //发送到队列去计算jxb收益
        UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
        userJxbIncomeEntity.setUserId(userInfoEntity.getId());
        userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
        userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_JbjIncome);
//        userJxbIncomeEntity.setIncome(jbjEntity.getCycleObtain());
        userJxbIncomeEntity.setIncome(BigDecimal.valueOf(456000));
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);


        logger.info("\n---> jbj计算收益的时间: 上一个收益时间:" + jbjNextIncomeTime + "下一个收益时间:" + jbjNextIncomeTime +
                "\n---> jbj收益:" + jbjEntity.getCycleObtain());

    }

    /**
     * 用户产品收益
     *
     * @param incomeUserProduct         产生收益的产品
     * @param userProductIncomeEntities 产品收益记录
     */

    void productIncome(UserInfoEntity userInfoEntity, List<UserProductEntity> incomeUserProduct, List<UserProductIncomeEntity> userProductIncomeEntities) {

        LocalDateTime curTime = TimeZoneUtil.now();

        String logbase = "产品收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
                + "  当前时间:" + curTime.format(df_time);

        //新产生的收益
        BigDecimal newIncome = BigDecimal.valueOf(0);


        List<UserProductEntity> pts = userInfoEntity.getProductList();

        if (pts == null)
            return;
        for (int i = 0; i < pts.size(); i++) {

            UserProductEntity userProductEntity = pts.get(i);
            ProductEntity pt = userProductEntity.getProduct();

            LocalDateTime purchaseTime = pts.get(i).getPurchaseTime();


            UserProductIncomeEntity userProductIncome = new UserProductIncomeEntity();
            userProductIncome.setUserProductId(userProductEntity.getId());
            userProductIncome.setIncome(BigDecimal.valueOf(0));
            if (pt.getType() == 1) {//到期返本,按天计算收益


                double price = pt.getPrice().doubleValue();

                double dailyrate = pt.getDailyRate().doubleValue();

                long days = ChronoUnit.DAYS.between(purchaseTime.toLocalDate(), curTime.toLocalDate());

                int returnCycle = pt.getReturnCycle();
                logger.info(logbase + "   到期返本 --- 周期:" + returnCycle + " 距离天数:" + days);
                //看结算时间来确认范围
                if (days < returnCycle) {

                    double dailyIncome = price * dailyrate;
                    newIncome = newIncome.add(BigDecimal.valueOf(dailyIncome));

                    userProductIncome.setIncome(BigDecimal.valueOf(dailyIncome));

                    logger.info("日收益:" + dailyIncome);

                } else if (days == returnCycle) {//返本 + 收益


                    double dailyIncome = price * dailyrate;

                    BigDecimal productincome = pt.getPrice().add(BigDecimal.valueOf(dailyIncome));
                    userProductIncome.setIncome(productincome);

                    newIncome = newIncome.add(productincome);
                    logger.info("返本:" + newIncome);
                }

            } else if (pt.getType() == 2) { //一直有奖励

                List<ProductCycleRewardRuleEntity> rules = pt.getRules();
                double income = 0;

                long days = ChronoUnit.DAYS.between(purchaseTime.toLocalDate(), curTime.toLocalDate());

                long cycle = pt.getCycle();

                int cycleIndex = (int) (days / cycle);

                logger.info(logbase + "   周期:" + cycle + "   周期索引:" + cycleIndex + "   距离购买时间天数:" + days);


                //在周期范围内
                if (rules.size() > cycleIndex) {

                    BigDecimal dailyIncome = rules.get(cycleIndex).getDailyIncome();
                    newIncome = newIncome.add(dailyIncome);

                    userProductIncome.setIncome(dailyIncome);

                    logger.info("永久分红-日收益:" + dailyIncome);
                } else {//范围外

                    BigDecimal dailyIncome = rules.get(rules.size() - 1).getDailyIncome();
                    newIncome = newIncome.add(dailyIncome);

                    userProductIncome.setIncome(dailyIncome);
                    logger.info("永久分红-最终日收益:" + dailyIncome);
                }

            } else {

                logger.warn(logbase + "  没有该类型产品 --- " + pt.getType());
                continue;
            }
            //记录有收益的卡
            incomeUserProduct.add(userProductEntity);

            //收益记录
            userProductIncomeEntities.add(userProductIncome);

        }

        if (newIncome.doubleValue() > 0) {


            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
            userJxbIncomeEntity.setUserId(userInfoEntity.getId());

            userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_Product);
            userJxbIncomeEntity.setIncome(newIncome);
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
        }
    }


    /**
     * 原始股收益
     * initial share
     */
    void initialShareIncome(UserInfoEntity userInfoEntity, List<UserShareEntity> incomeUserShare) {

        LocalDateTime curTime = TimeZoneUtil.now();
        String logbase = "原始股收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
                + "  当前时间:" + curTime.format(df_time);


        logger.info(logbase);
        List<UserShareEntity> shares = userInfoEntity.getShareList();

        //当前收益，未进行收益的总收益

        BigDecimal newIncome = BigDecimal.valueOf(0);


        if (shares == null) return;

        for (int i = 0; i < shares.size(); i++) {


            UserShareEntity userShare = shares.get(i);

            ShareEntity shareEntity = userShare.getShareEntity();

            BigDecimal dailyIncome = shareEntity.getDailyDividends();

            LocalDateTime preIncomeTime = userShare.getPreIncomeTime();

            //距离上一次收益时间小于周期天数，则不处理
//            if (preIncomeTime != null) {
//                long daysFromIncomeTime = ChronoUnit.DAYS.between(preIncomeTime.toLocalDate(), curTime.toLocalDate());
//
//                if (daysFromIncomeTime < 1) {
//                    logger.warn(logbase + " 距离上次收益时间小于1天" + " 上一次时间:" + preIncomeTime.format(df_time) + " 距离上一次时长:" + daysFromIncomeTime);
//                    continue;
//                }
//            }

            incomeUserShare.add(userShare);
            newIncome = newIncome.add(dailyIncome);

        }


        if (newIncome.doubleValue() > 0) {
            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
            userJxbIncomeEntity.setUserId(userInfoEntity.getId());
            userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_InitialShare);
            userJxbIncomeEntity.setIncome(newIncome);
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
        }

    }


    /**
     * 卡收益
     * care share
     */
    void cardIncome(UserInfoEntity userInfoEntity, List<UserCardEntity> incomeUserCard, List<UserCardIncomeEntity> cardIncomeEntities) {


        List<UserCardEntity> cardList = userInfoEntity.getCardList();

        BigDecimal newIncome = BigDecimal.valueOf(0);

        LocalDateTime curTime = TimeZoneUtil.now();

        String logbase = "卡收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
                + "  当前时间:" + curTime.format(df_time);

        if (cardList == null) return;

        for (int i = 0; i < cardList.size(); i++) {

            UserCardEntity userCard = cardList.get(i);

            CardEntity card = userCard.getCardEntity();

            List<CardCycleRewardRuleEntity> rules = userCard.getCardEntity().getRules();

            //距离购卡时间过去了多少天
            long days = ChronoUnit.DAYS.between(userCard.getPurchaseTime().toLocalDate(), curTime.toLocalDate());

            //当天则忽略
            if (days == 0) continue;

            //一个周期的时间,默认7天
            long cycleTime = card.getCycleTime();

            LocalDateTime preIncomeTime = userCard.getPreIncomeTime();

            /*降低复杂度 取消时间检测*/
            //距离上一次收益时间小于周期天数，则不处理
//            if (preIncomeTime != null) {
//                long daysFromIncomeTime = ChronoUnit.DAYS.between(preIncomeTime.toLocalDate(), curTime.toLocalDate());
//
//                if (daysFromIncomeTime < cycleTime) {
//                    logger.warn(logbase + " 距离上次收益时间小于周期天数 >>> " + " 周期时长:" + cycleTime + " 距离上一次时长:" + daysFromIncomeTime);
//                    continue;
//                }
//            }


            //没到指定周期不奖励
            if ((days - 1) % cycleTime != 0) continue;
            //第几个周期，从1起算，1代表第一个周期
            int cycleIndex = (int) ((days - 1) / cycleTime);
            logger.info(logbase + " 购买时间:" + userCard.getPurchaseTime().format(df_time) + " 周期时长:" + cycleTime + " 距离购买时长:" + days + "天" +
                    " 计算索引:" + cycleIndex);
            if (cycleIndex == 0) continue;
            UserCardIncomeEntity userCardIncomeEntity = new UserCardIncomeEntity();
            userCardIncomeEntity.setUserCardId(userCard.getId());
            userCardIncomeEntity.setIncomeCycleIndex(cycleIndex);


            if (cycleIndex > card.getCycleMaxCount())
                continue;

            CardCycleRewardRuleEntity rule = null;
            //rules最后一个 代表最终周期奖励规则
            if (cycleIndex <= rules.size()) {
                rule = rules.get(cycleIndex - 1);
                if (rule.getCycleIndex() != cycleIndex) {
                    logger.warn(logbase + "\n周期索引计算异常---> 对应的周期索引:" + rule.getCycleIndex());
                    continue;
                }
            }


            //记录有收益的卡
            incomeUserCard.add(userCard);
            //收益记录
            userCardIncomeEntity.setIncome(rule.getCycleIndexReward());
            userCardIncomeEntity.setCardId(card.getId());
            cardIncomeEntities.add(userCardIncomeEntity);

            //累加收益
            newIncome = newIncome.add(rule.getCycleIndexReward());
        }


        if (newIncome.doubleValue() > 0) {
            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
            userJxbIncomeEntity.setUserId(userInfoEntity.getId());
            userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_Card);
            userJxbIncomeEntity.setIncome(newIncome);
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
        }

    }

    int balanceIncome(UserInfoEntity userInfoEntity) {

        String logbase = "余额收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()+"-"
                +userInfoEntity.getId()
                + "  余额:" + userInfoEntity.getJxbBalance();
        logger.info(logbase);
        UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
        userJxbIncomeEntity.setUserId(userInfoEntity.getId());
        userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
        userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_BalanceIncome);

        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
        return 0;
    }


}
