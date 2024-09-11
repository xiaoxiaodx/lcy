package com.lcy.ky.service.schedule;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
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
import java.util.stream.Collectors;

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
    UserJbjIncomeService jbjIncomeService;
    @Autowired
    ProductService productService;

    @Autowired
    ProductCycleRewardRuleService productCycleRewardRuleService;
    @Autowired
    CardCycleRewardRuleService cardCycleRewardRuleService;
    @Autowired
    CardService cardService;
    @Autowired
    ShareService shareService;

    @Autowired
    JbjService jbjService;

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

        //查询用户财产信息
        List<UserInfoEntity> allUser = userInfoService.list();

        //用户产品
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("purchase_status",2);
        //用户购买成功的产品
        List<UserProductEntity> allUserProduct = userProductService.list(queryWrapper);
        //用户购买成功的原始股
        List<UserShareEntity> allUserShare = userShareService.list(queryWrapper);
        //用户购买成功的卡
        List<UserCardEntity> allUserCard = userCardService.list(queryWrapper);

        //所有产品
        List<ProductEntity> allProduct = productService.list();
        //所有原始股
        List<ShareEntity> allShare = shareService.list();
        //所有卡
        List<CardEntity> allCard = cardService.list();

        //所有产品规则
        List<ProductCycleRewardRuleEntity> productRules = productCycleRewardRuleService.list();
        //所有卡规则
        List<CardCycleRewardRuleEntity> cardRules = cardCycleRewardRuleService.list();

        List<UserInfoEntity> userInfoPropertys = allUser.stream().map(user -> {

            allUserProduct.stream().filter(item -> item
                    .getUserId().intValue() == user.getId().intValue()).forEach(item1 -> {

                if (user.getProductList() == null)
                    user.setProductList(new ArrayList<>());

                ProductEntity pe = allProduct.stream().filter(item -> item.getId() == item1.getProductId())
                        .findFirst().orElse(null);
                if (pe != null) {
                    List<ProductCycleRewardRuleEntity> rules = productRules.stream()
                            .filter(item -> item.getProductId() == pe.getId()).collect(Collectors.toList());
                    pe.setRules(rules);
                }

                item1.setProduct(pe);
                user.getProductList().add(item1);
            });

            allUserShare.stream().filter(item -> item
                    .getUserId().intValue() == user.getId().intValue()).forEach(item1 -> {

                if (user.getShareList() == null)
                    user.setShareList(new ArrayList<>());

                ShareEntity se = allShare.stream().filter(item -> item.getId() == item1.getShareId())
                        .findFirst().orElse(null);
                item1.setShareEntity(se);
                user.getShareList().add(item1);

            });

            allUserCard.stream().filter(item -> item
                    .getUserId().intValue() == user.getId().intValue()).forEach(item1 -> {

                if (user.getCardList() == null)
                    user.setCardList(new ArrayList<>());


                CardEntity ce = allCard.stream().filter(item -> item.getId() == item1.getCardId())
                        .findFirst().orElse(null);
                if (ce != null) {
                    List<CardCycleRewardRuleEntity> rules = cardRules.stream()
                            .filter(item -> item.getCardId() == ce.getId()).collect(Collectors.toList());
                    ce.setRules(rules);
                }
                item1.setCardEntity(ce);
                user.getCardList().add(item1);
            });

            return user;
        }).collect(Collectors.toList());


//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.eq("id", 1);
//        GlobalParameterEntity globalParameter = globalParameterService.getOne(queryWrapper);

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

        //产生收益的jbj
        List<UserJbjIncomeEntity> jbjIncomeList = new ArrayList<>();

        //jbj缴费记录
        List<UserJbjIncomeEntity> jbjPayList = jbjIncomeService.list();;
        JbjEntity jbjEntity = jbjService.getOne(Wrappers.<JbjEntity>query().eq("id", 1));
        List<UserInfoEntity> jbjIncomeUser = new ArrayList<>();
        for (int i = 0; i < userInfoPropertys.size(); i++) {


            UserInfoEntity userInfoEntity = userInfoPropertys.get(i);

            incomeSettlement.productIncome(userInfoEntity, incomeUserProductList, userProductIncomeList);

            incomeSettlement.cardIncome(userInfoEntity, incomeUserCardList, cardIncomeList);

            incomeSettlement.initialShareIncome(userInfoEntity, incomeUserShare);

            incomeSettlement.jbjIncome(userInfoEntity,jbjEntity, jbjIncomeList,jbjPayList,jbjIncomeUser);

            incomeSettlement.balanceIncome(userInfoEntity);

        }

        //更新产品收益时间 及 插入收益记录
        if (incomeUserProductList.size() > 0)
            userProductService.batchUpdateIncomeTime(incomeUserProductList);
        if (userProductIncomeList.size() > 0)
            userProductIncomeService.batchInsert(userProductIncomeList);

        //更新卡收益时间 及 插入收益记录
        if (incomeUserCardList.size() > 0)
            userCardService.batchUpdateIncomeTime(incomeUserCardList);
        if (cardIncomeList.size() > 0)
            userCardIncomeService.batchInsert(cardIncomeList);

        //批量更新原始股收益时间  ,原始股收益都一样 就不插入收益记录了
        if (incomeUserShare.size() > 0)
            userShareService.batchUpdateIncomeTime(incomeUserShare);

        if(jbjIncomeList.size()>0)
            jbjIncomeService.batchInsert(jbjIncomeList);

        if(jbjIncomeUser.size()>0)
            userInfoService.batchUpdateJbjNextIncomeTime(jbjIncomeUser);

    }
}