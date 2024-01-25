package com.lcy.ky.service.schedule;


import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lcy.ky.entity.*;
import com.lcy.ky.rabbitmq.UserCashIncomeMsg;
import com.lcy.ky.service.JbjService;
import com.lcy.ky.service.UserJbjIncomeService;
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
    JbjService jbjService;
    @Autowired
    UserJbjIncomeService jbjIncomeService;


    @Autowired
    RabbitTemplate rabbitTemplate;

    /**
     * jbj分红 --- 当月固定某一天发放
     * 返回0 代表成功
     * 返回1 代表已经购买过了
     * 返回2 代表领取中断过 有异常
     * 返回3 代表领取完了
     */
    void jbjIncome(UserInfoEntity userInfoEntity,List<UserJbjIncomeEntity> jbjIncomeList) {


        LocalDateTime jbjNextIncomeTime = userInfoEntity.getJbjNextIncomeTime();

        String logbase = "\njbj分红---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
                + "  上一次分红时间:" + (jbjNextIncomeTime.format(df_time) == null ? "null" : jbjNextIncomeTime.format(df_time))
                + "  当前时间:" + LocalDateTime.now().format(df_time);

        if (jbjNextIncomeTime == null) {

            logger.warn(logbase + "\n------>收益时间未设置");
            return;
        }
        long days = ChronoUnit.DAYS.between(jbjNextIncomeTime.toLocalDate(), LocalDateTime.now().toLocalDate());

        if (days != 0)
            return;

        JbjEntity jbjEntity = jbjService.getOne(Wrappers.<JbjEntity>query().eq("id", 1));
        List<UserJbjIncomeEntity> jbjIncomeEntities = jbjIncomeService.list();
        //当前收益，未进行收益的总收益
        BigDecimal totalIncome = userInfoEntity.getJbjIncome();

        //规定最低持续缴费次数
        int minLastsCount = jbjEntity.getLastsPaymentMinCount().intValue();

        //规定最大领取次数
        int maxObtainCount = jbjEntity.getCycleObtainMaxCount();

        //缴费次数
        List<UserJbjIncomeEntity> payList = jbjIncomeEntities.stream().filter(item -> item.getIncome().doubleValue() < 0).collect(Collectors.toList());
        List<UserJbjIncomeEntity> obtainList = jbjIncomeEntities.stream().filter(item -> item.getIncome().doubleValue() > 0).collect(Collectors.toList());

        int jbjPayCount = payList.size();

        double jbjIncome = 0;


        //满足缴费次数，开始分红
        if (jbjPayCount >= minLastsCount) {


            if (obtainList.size() >= maxObtainCount) {
                logger.warn(logbase + "\t\t\t---> 奖励领取完毕");
                return;
            }

            userInfoEntity.setJbjIncome(totalIncome.add(jbjEntity.getCycleObtain()));
            //支付的第一个时间认为是购买时间
//            LocalDateTime purchaseTime = payList.get(0).getIncomeTime();

            //最后一个时间开始计算收益时间
            LocalDateTime obtainTime = payList.get(jbjPayCount-1).getIncomeTime();

            int obtsize = obtainList==null?0:obtainList.size();

            //
            LocalDateTime nextPurchaseStartT = obtainTime.plusMonths(obtsize);


            Random random = new Random();
            int nextdays = 1 + 26 * random.nextInt();
            LocalDateTime nextTime = nextPurchaseStartT.plusDays(nextdays);


            UserJbjIncomeEntity jbjIncomeEntity = new UserJbjIncomeEntity();
            jbjIncomeEntity.setIncomeTime(LocalDateTime.now());
            jbjIncomeEntity.setUserId(userInfoEntity.getId());
            jbjIncomeEntity.setJbjId(jbjEntity.getId());
            jbjIncomeEntity.setIncome(jbjEntity.getCycleObtain());

            jbjIncomeList.add(jbjIncomeEntity);
            userInfoEntity.setJbjNextIncomeTime(nextTime);


            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
            userJxbIncomeEntity.setIncomeTime(LocalDateTime.now());
            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_JbjIncome);
            userJxbIncomeEntity.setIncome(jbjEntity.getCycleObtain());
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey,userJxbIncomeEntity);


            logger.info(logbase + "\n---> jbj计算收益的时间:" + obtainTime + " 上一个收益时间:" + jbjNextIncomeTime + "下一个收益时间:" + nextTime +
                    "\n---> jbj收益:" + totalIncome + "  分红:" + jbjIncome);


        }

        logger.info(logbase + "   >>>>>>还未产生分红<<<<<<");
    }

    /**
     * 用户产品收益
     *
     * @param incomeUserProduct         产生收益的产品
     * @param userProductIncomeEntities 产品收益记录
     */

    int productIncome(UserInfoEntity userInfoEntity, List<UserProductEntity> incomeUserProduct, List<UserProductIncomeEntity> userProductIncomeEntities) {

        LocalDateTime curTime = LocalDateTime.now();

        String logbase = "产品收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
                + "  当前时间:" + curTime.format(df_time);

        //当前收益，未进行收益的总收益
        BigDecimal productIncome = userInfoEntity.getProductIncome();

        BigDecimal jbxBalance = userInfoEntity.getJxbBalance();
        BigDecimal newIncome  = BigDecimal.valueOf(0);


        List<UserProductEntity> pts = userInfoEntity.getProductList();


        for (int i = 0; i < pts.size(); i++) {

            UserProductEntity userProductEntity = pts.get(i);
            ProductEntity pt = userProductEntity.getProduct();

            LocalDateTime purchaseTime = pts.get(i).getPurchaseTime();


            UserProductIncomeEntity userProductIncome = new UserProductIncomeEntity();
            userProductIncome.setUserProductId(userProductEntity.getId());

            if (pt.getType() == 1) {//到期返本,按天计算收益


                double price = pt.getPrice().doubleValue();

                double dailyrate = pt.getDailyRate().doubleValue();

                long days = ChronoUnit.DAYS.between(purchaseTime.toLocalDate(), curTime.toLocalDate());


                int returnCycle = pt.getReturnCycle();

                //看结算时间来确认范围
                if (days < returnCycle) {

                    double dailyIncome = price * dailyrate;
                    newIncome = newIncome.add(BigDecimal.valueOf(dailyIncome));

                    userProductIncome.setIncome(BigDecimal.valueOf(dailyIncome));

                    logger.info(logbase + "  到期返本-日收益:" + dailyIncome);

                } else if (days == returnCycle) {//返本


                    newIncome = newIncome.add(pt.getPrice());

                    userProductIncome.setIncome(pt.getPrice());

                    logger.info(logbase + "  到期返本-返本:" + pt.getPrice());
                }

            } else if (pt.getType() == 2) { //一直有奖励

                List<ProductCycleRewardRuleEntity> rules = pt.getRules();
                double income = 0;

                long days = ChronoUnit.DAYS.between(purchaseTime.toLocalDate(), curTime.toLocalDate());

                long cycle = pt.getCycle();

                int cycleIndex = (int) (days % cycle);

                //在周期范围内
                if (rules.size() > cycleIndex) {

                    BigDecimal dailyIncome = rules.get(cycleIndex).getDailyIncome();
                    newIncome = newIncome.add(dailyIncome);

                    userProductIncome.setIncome(dailyIncome);

                    logger.info(logbase + "  永久分红-日收益:" + dailyIncome);
                } else {//范围外

                    BigDecimal dailyIncome = rules.get(rules.size() - 1).getDailyIncome();
                    newIncome = newIncome.add(dailyIncome);

                    userProductIncome.setIncome(dailyIncome);
                    logger.info(logbase + "  永久分红-最终日收益:" + dailyIncome);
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

        if(newIncome.doubleValue()>0) {
            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
            userJxbIncomeEntity.setIncomeTime(LocalDateTime.now());
            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_Product);
            userJxbIncomeEntity.setIncome(newIncome);
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
        }

        return 0;
    }


    /**
     * 原始股收益
     * initial share
     */
    int initialShareIncome(UserInfoEntity userInfoEntity, List<UserShareEntity> incomeUserShare) {

        LocalDateTime curTime = LocalDateTime.now();
        String logbase = "产品收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
                + "  当前时间:" + curTime.format(df_time);


        List<UserShareEntity> shares = userInfoEntity.getShareList();

        //当前收益，未进行收益的总收益

        BigDecimal newIncome  = BigDecimal.valueOf(0);




        for (int i = 0; i < shares.size(); i++) {


            UserShareEntity userShare = shares.get(i);

            ShareEntity shareEntity = userShare.getShareEntity();

            BigDecimal dailyIncome = shareEntity.getDailyDividends();

            LocalDateTime preIncomeTime = userShare.getPreIncomeTime();

            //距离上一次收益时间小于周期天数，则不处理
            if (preIncomeTime != null) {
                long daysFromIncomeTime = ChronoUnit.DAYS.between(preIncomeTime.toLocalDate(), curTime.toLocalDate());

                if (daysFromIncomeTime < 1) {
                    logger.warn(logbase + " 距离上次收益时间小于1天" + " 上一次时间:" + preIncomeTime.format(df_time) + " 距离上一次时长:" + daysFromIncomeTime);
                    continue;
                }
            }

            incomeUserShare.add(userShare);
            newIncome = newIncome.add(dailyIncome);

        }


        if(newIncome.doubleValue()>0) {
            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
            userJxbIncomeEntity.setIncomeTime(LocalDateTime.now());
            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_InitialShare);
            userJxbIncomeEntity.setIncome(newIncome);
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
        }
        return 0;
    }


    /**
     * 卡收益
     * care share
     */
    int cardIncome(UserInfoEntity userInfoEntity, List<UserCardEntity> incomeUserCard, List<UserCardIncomeEntity> cardIncomeEntities) {


        List<UserCardEntity> cardList = userInfoEntity.getCardList();


//        BigDecimal jbxBalance = userInfoEntity.getJxbBalance();
        BigDecimal newIncome  = BigDecimal.valueOf(0);

//        BigDecimal cardlIncome = userInfoEntity.getCardIncome();


        LocalDateTime curTime = LocalDateTime.now();


        String logbase = "卡收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
                + "  当前时间:" + curTime.format(df_time);


        for (int i = 0; i < cardList.size(); i++) {

            UserCardEntity userCard = cardList.get(i);

            CardEntity card = userCard.getCardEntity();

            List<CardCycleRewardRuleEntity> rules = userCard.getCardEntity().getRules();

            //距离购卡时间过去了多少天
            long days = ChronoUnit.DAYS.between(userCard.getPurchaseTime().toLocalDate(), curTime.toLocalDate());

            //一个周期的时间,默认7天
            long cycleTime = card.getCycleTime();

            LocalDateTime preIncomeTime = userCard.getPreIncomeTime();


            //距离上一次收益时间小于周期天数，则不处理
            if (preIncomeTime != null) {
                long daysFromIncomeTime = ChronoUnit.DAYS.between(preIncomeTime.toLocalDate(), curTime.toLocalDate());

                if (daysFromIncomeTime < cycleTime) {
                    logger.warn(logbase + " 距离上次收益时间小于周期天数 >>> " + " 周期时长:" + cycleTime + " 距离上一次时长:" + daysFromIncomeTime);
                    continue;
                }
            }
            //第几个周期，从0起算，0代表第一个周期
            int cycleIndex = (int) ((days - 1) % cycleTime);

            logger.info(logbase + " 购买时间:" + userCard.getPurchaseTime().format(df_time) + " 周期时长:" + cycleTime + " 距离购买时长:" + days + "天" +
                    " 计算索引:" + cycleIndex);

            UserCardIncomeEntity userCardIncomeEntity = new UserCardIncomeEntity();
            userCardIncomeEntity.setUserCardId(userCard.getCardId());
            userCardIncomeEntity.setIncomeCycleIndex(cycleIndex);

            CardCycleRewardRuleEntity rule = null;
            //rules最后一个 代表最终周期奖励规则
            if (cycleIndex < rules.size() - 1) {

                rule = rules.get(cycleIndex);
                if (rule.getCycleIndex() != cycleIndex) {
                    logger.warn(logbase + "\n周期索引计算异常---> 对应的周期索引:" + rule.getCycleIndex());
                    continue;
                }

            } else {
                rule = rules.get(rules.size() - 1);
            }
            //记录有收益的卡
            incomeUserCard.add(userCard);
            //收益记录
            userCardIncomeEntity.setIncome(rule.getCycleIndexReward());
            cardIncomeEntities.add(userCardIncomeEntity);

            //累加收益
            newIncome = newIncome.add(rule.getCycleIndexReward());
        }


        if(newIncome.doubleValue()>0) {
            UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
            userJxbIncomeEntity.setIncomeTime(LocalDateTime.now());
            userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_Card);
            userJxbIncomeEntity.setIncome(newIncome);
            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);
        }

        return 0;
    }

    int balanceIncome(UserInfoEntity userInfoEntity) {

        UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
        userJxbIncomeEntity.setIncomeTime(LocalDateTime.now());
        userJxbIncomeEntity.setType(UserJxbIncomeEntity.Type_BalanceIncome);

        return 0;
    }


}
