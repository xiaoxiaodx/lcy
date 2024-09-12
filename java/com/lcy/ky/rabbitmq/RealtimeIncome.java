//package com.lcy.ky.rabbitmq;
//
//import com.lcy.ky.entity.*;
//
//import com.lcy.ky.utils.TimeZoneUtil;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.time.temporal.ChronoUnit;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Random;
//import java.util.stream.Collectors;
//
//import static com.lcy.ky.entity.UserJxbIncomeEntity.Type_Promotion;
//import static com.lcy.ky.rabbitmq.RabbitmqListen.*;
//import static com.lcy.ky.rabbitmq.UserCashIncomeMsg.Cash_Income_Type_Team;
//import static com.lcy.ky.rabbitmq.UserCostMsg.Cost_Type_Share;
//
//
//@Component
//public class RealtimeIncome {
//
//
//    Logger logger = LoggerFactory.getLogger(RealtimeIncome.class);
//
//    DateTimeFormatter df_time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//
//
//    @Autowired
//    RabbitTemplate rabbitTemplate;
//
//    /**
//     * 返回0 代表成功
//     * 返回1 代表重复签到
//     */
//    SignInEntity signInIncome(UserInfoEntity userInfoEntity, GlobalParameterEntity rule, LocalDateTime signinTime) {
//
//        LocalDateTime signinPreTime = userInfoEntity.getSigninPreTime();
//
//
//        double maxR = rule.getSignInDailyMaxReward().doubleValue();
//        double minR = rule.getSignInDailyMinReward().doubleValue();
//
//        Random random = new Random();
//        double reward = minR + (maxR - minR) * random.nextDouble();
//
//        //对随机值保留一位小数
//        BigDecimal rd = new BigDecimal(reward);
//        rd = rd.setScale(1, RoundingMode.HALF_UP);
//
//        //这次签到收益
//        BigDecimal signInincome = rd.setScale(1, RoundingMode.HALF_UP);
//
//        //当前余额
//        BigDecimal curJxbBalance = userInfoEntity.getJxbBalance();
//
//        //签到额外奖励
//        BigDecimal signinExtra = BigDecimal.valueOf(0);
//
//        int signinCount = userInfoEntity.getSignInCount();
//
//        //计算持续签到天数
//        long days = 0;
//        if (signinPreTime == null) days = 1;
//        else
//            days = ChronoUnit.DAYS.between(signinPreTime.toLocalDate(), signinTime.toLocalDate());
//        int signinLastsDays = userInfoEntity.getSigninLastsDays();
//
//        String logbase = "\n签到收益---> 用户:" + userInfoEntity.getName() + "-" + userInfoEntity.getUsername()
//                + "  上一次签到时间:" + (signinPreTime == null?"null":signinPreTime.format(df_time))
//                + "  签到时间:" + signinTime.format(df_time)
//                + "  持续签到天数:" + signinLastsDays;
//
//        if (days == 0) {
//            logger.warn(logbase + "   重复签到");
//            return null;
//        } else if (days == 1)
//            signinLastsDays += 1;
//        else {//超过1天，则代表不连续，连续签到重新计数
//            signinLastsDays = 1;
//            userInfoEntity.setSigninLastsDays(1);
//        }
//
//        int additionCycle = rule.getSignInAdditionalCycle();
//        //周期额外奖励
//        if (signinLastsDays % additionCycle == 0) {
//
//            int cycleCount = signinLastsDays % additionCycle;
//
//            signinExtra = rule.getSignInCycleAdditionalReward().multiply(BigDecimal.valueOf(cycleCount));
//        }
//
//        userInfoEntity.setSigninLastsDays(signinLastsDays);
//        userInfoEntity.setSigninPreTime(signinTime);
//        userInfoEntity.setSignInCount(signinCount + 1);
//        userInfoEntity.setSignInIncome(userInfoEntity.getSignInIncome().add(signInincome.add(signinExtra)));
//
//        logger.info(logbase + "  收益余额:" + curJxbBalance + "  签到奖励:" + signInincome + "  额外奖励:" + signinExtra);
//
//        SignInEntity signInEntity = new SignInEntity();
//        signInEntity.setSignInDate(signinTime.toLocalDate());
//        signInEntity.setReward(signInincome);
//        signInEntity.setUserId(userInfoEntity.getId());
//        signInEntity.setAdditionalReward(signinExtra);
//        signInEntity.setCreateTime(signinTime);
//        return signInEntity;
//    }
//
//
//    /**
//     * 返回需要更新的用户
//     */
//    List<UserInfoEntity> promotionIncome(List<UserCostMsg> userCostList, Map<Integer, UserInfoEntity> allUserMap,
//                                         List<UserPromotionIncomeEntity> promotionIncomeList) {
//
//
//        Map<Integer, UserInfoEntity> updateUserMap = new HashMap<>();
//        userCostList.stream().forEach(userCost -> {
//
//            UserInfoEntity userinfo = allUserMap.get(userCost.getUserId());
//            Integer curLevel = 0;
//
//            updateIncome(userinfo, userCost, allUserMap, updateUserMap, promotionIncomeList, curLevel);
//
//        });
//
//        return updateUserMap.values().stream().collect(Collectors.toList());
//    }
//
//    /**
//     * 根据消费的用户，计算自己及团队奖
//     */
//    void updateIncome(UserInfoEntity userInfo, UserCostMsg userCostMsg,
//                      Map<Integer, UserInfoEntity> allUserMap,
//                      Map<Integer, UserInfoEntity> updateUserMap,
//                      List<UserPromotionIncomeEntity> promotionIncomeList,
//                      Integer curLevel) {
//
//        //超过3则不计算
//        if (curLevel > 3) return;
//
//        //记录需要更新的数据
//        if (userInfo != null)
//            updateUserMap.put(userInfo.getId(), userInfo);
//
//
//        //更新增加的业绩
//        BigDecimal money = userCostMsg.getCost();
//
//        UserPromotionIncomeEntity pincome = new UserPromotionIncomeEntity();
//        pincome.setCost(money);
//        pincome.setCostType(userCostMsg.getType());
//        pincome.setCostName(userCostMsg.getName());
//        pincome.setCostUserId(userCostMsg.getUserId());
//        pincome.setIncomeUserName(userInfo.getName());
//        pincome.setIncomeUserId(userInfo.getId());
//
//        //团队收益在这里
//        updateTeamAchievement(userInfo, userCostMsg, pincome);
//
//        //3个等级的推广奖励
//        UserJxbIncomeEntity jxbIncome = null;
//        BigDecimal prate = BigDecimal.valueOf(0);
//        if (curLevel == 1) {
//
//
//            jxbIncome = new UserJxbIncomeEntity();
//            prate = BigDecimal.valueOf(0.13);
//
//            pincome.setIpo(10000);
//            //是原始股，才增加IPO
//            if(userCostMsg.getType()==Cost_Type_Share) {
//                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_IpoIncomeRouteKey, new UserIpoMsg(userInfo.getId(), 10000, 0));
//            }
//        } else if (curLevel == 2) {
//            jxbIncome = new UserJxbIncomeEntity();
//            prate = BigDecimal.valueOf(0.03);
//
//        } else if (curLevel == 3) {
//            jxbIncome = new UserJxbIncomeEntity();
//            prate = BigDecimal.valueOf(0.01);
//        }
//
//        if (jxbIncome != null) {
//            //将健享宝收益发出去计算
//            jxbIncome.setIncome(money.multiply(prate));
//            jxbIncome.setIncomeTime(TimeZoneUtil.now());
//            jxbIncome.setUserId(userInfo.getId());
//            jxbIncome.setType(Type_Promotion);
//            jxbIncome.setBalance(userInfo.getJxbBalance());
//
//            pincome.setPromotionLevel(curLevel);
//            pincome.setPromotionReward(money.multiply(prate));
//
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, jxbIncome);
//        }
//
//        Integer parentId = userInfo.getParentId();
//        UserInfoEntity parent = allUserMap.get(parentId);
//        promotionIncomeList.add(pincome);
//        if (parent != null) {
//            updateIncome(parent, userCostMsg, allUserMap, updateUserMap, promotionIncomeList, curLevel+1);
//        }
//
//    }
//
//
//    void updateTeamAchievement(UserInfoEntity userInfo, UserCostMsg userCostMsg, UserPromotionIncomeEntity pincome) {
//
//        BigDecimal money = userCostMsg.getCost();
//
//        BigDecimal teamAchievement = userInfo.getTeamAchievement();
//
//        BigDecimal achievementRewardRate = BigDecimal.valueOf(0);
//
//
//        if (teamAchievement.compareTo(BigDecimal.valueOf(10000)) < 0) {
//
//        } else if (teamAchievement.compareTo(BigDecimal.valueOf(10000)) > 0 && teamAchievement.compareTo(BigDecimal.valueOf(100000)) < 0) {
//            //白银
//            achievementRewardRate = BigDecimal.valueOf(0.01);
//
//        } else if (teamAchievement.compareTo(BigDecimal.valueOf(100000)) > 0 && teamAchievement.compareTo(BigDecimal.valueOf(300000)) < 0) {
//            //黄金
//            achievementRewardRate = BigDecimal.valueOf(0.02);
//        } else if (teamAchievement.compareTo(BigDecimal.valueOf(300000)) > 0 && teamAchievement.compareTo(BigDecimal.valueOf(1000000)) < 0) {
//            //铂金
//            achievementRewardRate = BigDecimal.valueOf(0.03);
//        } else {
//            //砖石
//            achievementRewardRate = BigDecimal.valueOf(0.04);
//        }
//
//        //团队奖励
//        BigDecimal achievementReward = money.multiply(achievementRewardRate);
//        pincome.setCostUserId(userCostMsg.getUserId());
//        pincome.setIncomeUserName(userInfo.getName());
//        pincome.setUserTeamAchievement(teamAchievement);
//        pincome.setAchievenmentReward(achievementReward);
//
//        //业绩累加
//        teamAchievement = teamAchievement.add(money);
//
//        //根据新的业绩更新会员名称
//        if (teamAchievement.compareTo(BigDecimal.valueOf(10000)) < 0) {
//
//        } else if (teamAchievement.compareTo(BigDecimal.valueOf(10000)) > 0 && teamAchievement.compareTo(BigDecimal.valueOf(100000)) < 0) {
//            //白银
//            userInfo.setMemberLevel("白银会员");
//
//        } else if (teamAchievement.compareTo(BigDecimal.valueOf(100000)) > 0 && teamAchievement.compareTo(BigDecimal.valueOf(300000)) < 0) {
//            //黄金
//            userInfo.setMemberLevel("黄金会员");
//        } else if (teamAchievement.compareTo(BigDecimal.valueOf(300000)) > 0 && teamAchievement.compareTo(BigDecimal.valueOf(1000000)) < 0) {
//            //铂金
//            userInfo.setMemberLevel("白金会员");
//        } else {
//            //砖石
//            userInfo.setMemberLevel("钻石会员");
//        }
//
//        //更新团队业绩
//        userInfo.setTeamAchievement(teamAchievement);
//
//        //秒提，现金结算发出去计算
//        if (achievementReward.compareTo(BigDecimal.valueOf(0)) > 0) {
//
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashIncomeRouteKey,
//                    new UserCashIncomeMsg(Cash_Income_Type_Team, achievementReward, userInfo.getId()));
//
//        }
//    }
//
//}
