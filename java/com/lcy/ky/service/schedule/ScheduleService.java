package com.lcy.ky.service.schedule;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.entity.*;
import com.lcy.ky.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.lcy.ky.rabbitmq.RabbitmqListen.Rabbit_ExchangeName;
import static com.lcy.ky.rabbitmq.RabbitmqListen.Rabbit_JxbIncomeRouteKey;

@Service
public class ScheduleService {


    private Logger log = LoggerFactory.getLogger(ScheduleService.class);

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    CycleIncomeSettlement incomeSettlement;

    @Autowired
    UserCardIncomeService userCardIncomeService;
    @Autowired
    UserProductIncomeService userProductIncomeService;
    @Autowired
    UserShareIncomeService userShareIncomeService;

    @Autowired
    UserCardService userCardService;
    @Autowired
    UserProductService userProductService;
    @Autowired
    UserShareService userShareService;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    GlobalParameterService globalParameterService;

    /**
     * 周期更新收益，这里只产生收益记录
     * 收益汇总，因为有实时收益， 所以所有的收益由消息队列去统一汇总，
     * 这里将产生的收益及类型发送出去
     */
    //在一个特定的时间执行这个方法
    //cron 表达式
    @Scheduled(cron = "0 0 0 * * ?")  //每天凌晨后0秒开始执行一次
//    @Scheduled(cron = "0/1 * * * * ?")  //没1秒执行一次
    public void cycleSettlement() {

        log.info("\n*****************开始记录收益数据****************\n");

        List<UserInfoEntity> userInfoEntities = userInfoService.selectUserProperty();


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", 1);
        GlobalParameterEntity globalParameter = globalParameterService.getOne(queryWrapper);


        //所有产生收益的用户产品
        List<UserProductEntity> incomeUserProductList = new ArrayList<>();
        //所有产品产生的收益记录
        List<UserProductIncomeEntity> userProductIncomeList = new ArrayList<>();

        //产生收益的用户卡
        List<UserCardEntity> incomeUserCardList = new ArrayList<>();
        //卡收益记录
        List<UserCardIncomeEntity> cardIncomeList = new ArrayList<>();

        //原始股 --- 都有收益
        List<UserShareEntity> incomeUserShare = new ArrayList<>();

        //jbj收益
        List<UserJbjIncomeEntity> jbjIncomeList = new ArrayList<>();


        for (int i = 0; i < userInfoEntities.size(); i++) {


            UserInfoEntity userInfoEntity = userInfoEntities.get(i);

            incomeSettlement.productIncome(userInfoEntity, incomeUserProductList, userProductIncomeList);

            incomeSettlement.cardIncome(userInfoEntity, incomeUserCardList, cardIncomeList);

            incomeSettlement.initialShareIncome(userInfoEntity, incomeUserShare);

            incomeSettlement.jbjIncome(userInfoEntity, jbjIncomeList);

            incomeSettlement.balanceIncome(userInfoEntity);

        }

        userProductService.batchUpdateIncomeTime(incomeUserProductList);
        userProductIncomeService.batchInsert(userProductIncomeList);

        //批量更新收益时间
        if (incomeUserCardList.size() > 0)
            userCardService.batchUpdateIncomeTime(incomeUserCardList);

        //批量更新收益记录
        if (cardIncomeList.size() > 0)
            userCardIncomeService.batchInsert(cardIncomeList);

        //批量更新原始股收益时间
        if (incomeUserShare.size() > 0)
            userShareService.batchUpdateIncomeTime(incomeUserShare);




    }
}