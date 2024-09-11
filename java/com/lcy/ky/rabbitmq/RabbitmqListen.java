package com.lcy.ky.rabbitmq;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.config.MyLogger;
import com.lcy.ky.entity.*;

import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.service.*;
import com.lcy.ky.service.schedule.CycleIncomeSettlement;
import com.lcy.ky.utils.TimeZoneUtil;
import com.rabbitmq.client.Channel;
import io.swagger.models.auth.In;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.lcy.ky.entity.UserJxbIncomeEntity.*;
import static com.lcy.ky.rabbitmq.UserCashIncomeMsg.*;
import static com.lcy.ky.rabbitmq.UserCostMsg.*;


@Component
public class RabbitmqListen {


    static public final String Rabbit_ExchangeName = "com.lcy.ky";

    static public final String Rabbit_Delay_Exchange_Name = "com.lcy.ky.delay";
    static public final String Rabbit_JxbIncomeQueueName = "JxbIncome";
    static public final String Rabbit_JxbIncomeRouteKey = "com.lcy.ky.jxbIncome";

    static public final String Rabbit_IpoQueueName = "IpoIncome";
    static public final String Rabbit_IpoIncomeRouteKey = "com.lcy.ky.ipoIncome";

    //支付返回，则认为确实消费了
    static public final String Rabbit_UserCostQueueName = "UserCost";
    static public final String Rabbit_UserCostRouteKey = "com.lcy.ky.userCost";

    //第三方支付
    static public final String Rabbit_QieziCheckQueueName = "Qiezi";
    static public final String Rabbit_QieziChecktRouteKey = "com.lcy.ky.delay.qiezi";
    //现金收益
    static public final String Rabbit_CashIncomeQueueName = "CashIncome";
    static public final String Rabbit_CashIncomeRouteKey = "com.lcy.ky.cashincome";


    //代表现金结算完成， 分别是购买支出结算 和 收益奖励结算
    static public final String Rabbit_CashSettlementQueueName = "CashSettlementCompleted";
    static public final String Rabbit_CashSettlementRouteKey = "com.lcy.ky.cashsettlementcompleted";


    @Autowired
    RedisUserinfo redisUserinfo;
    @Autowired
    RabbitTemplate rabbitTemplate;
    @Autowired
    UserJxbIncomeService userJxbIncomeService;

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    SignInService signInService;
    @Autowired
    UserJbjIncomeService jbjIncomeService;

    @Autowired
    UserCardService userCardService;
    @Autowired
    UserProductService userProductService;
    @Autowired
    UserShareService userShareService;
    @Autowired
    UserJbjService userJbjService;
    @Autowired
    RealtimeIncome realtimeIncome;
    @Autowired
    CycleIncomeSettlement cycleIncomeSettlement;


    @Autowired
    MyRedissonLock mRedissonLock;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    static int sendFailCount = 0, consumerCount = 0;
    @Autowired
    RabbitAdmin rabbitAdmin;

    void createNormalQueue() {
        //创建一个用于提现结构获取的消息队列
        //创建交换机
        //Exchange exchange = new DirectExchange("zp.hb",true,false);
        logger.info("-------->>>>>>>>开始创建交换机");
        Exchange exchange = new DirectExchange(
                Rabbit_ExchangeName,
                true,
                false
        );

        rabbitAdmin.declareExchange(exchange);

        logger.info("-------->>>>>>>>开始创建消息队列");
        Queue queueJxbIncome = new Queue(Rabbit_JxbIncomeQueueName);
        rabbitAdmin.declareQueue(queueJxbIncome);
        rabbitAdmin.declareBinding(BindingBuilder.bind(queueJxbIncome).to(exchange).with(Rabbit_JxbIncomeRouteKey).and(null));

        Queue userconst = new Queue(Rabbit_UserCostQueueName);
        rabbitAdmin.declareQueue(userconst);
        rabbitAdmin.declareBinding(BindingBuilder.bind(userconst).to(exchange).with(Rabbit_UserCostRouteKey).and(null));


        Queue queueIpo = new Queue(Rabbit_IpoQueueName);
        rabbitAdmin.declareQueue(queueIpo);
        rabbitAdmin.declareBinding(BindingBuilder.bind(queueIpo).to(exchange).with(Rabbit_IpoIncomeRouteKey).and(null));


        Queue queuePaySucc = new Queue(Rabbit_CashSettlementQueueName);
        rabbitAdmin.declareQueue(queuePaySucc);
        rabbitAdmin.declareBinding(BindingBuilder.bind(queuePaySucc).to(exchange).with(Rabbit_CashSettlementRouteKey).and(null));


        Queue queueCashInome = new Queue(Rabbit_CashIncomeQueueName);
        rabbitAdmin.declareQueue(queueCashInome);
        rabbitAdmin.declareBinding(BindingBuilder.bind(queueCashInome).to(exchange).with(Rabbit_CashIncomeRouteKey).and(null));


        logger.info("-------->>>>>>>>执行完成");
    }

    void createDelayQueue() {
        /*
         * *创建一个延迟交换机 每个代理商一个交换机
         * */
        logger.info("-------->>>>>>>>开始创建延迟交换机");
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("x-delayed-type", "direct");
        Exchange exchange = new CustomExchange(
                Rabbit_Delay_Exchange_Name,
                "x-delayed-message",
                true,
                false,
                arguments
        );
        // DirectExchange  directExchange = ExchangeBuilder.directExchange(Rabbit_Delay_Exchange_Name).delayed().durable(true).build();
        rabbitAdmin.declareExchange(exchange);

        Queue queue = new Queue(Rabbit_QieziCheckQueueName);

        rabbitAdmin.declareQueue(queue);
        rabbitAdmin.declareBinding(BindingBuilder.bind(queue).to(exchange).with(Rabbit_QieziChecktRouteKey).and(null));

        logger.info("-------->>>>>>>>执行完成");

    }

    @PostConstruct
    public void init() {
        createNormalQueue();
        //createDelayQueue();

        rabbitTemplate.setConfirmCallback(new RabbitTemplate.ConfirmCallback() {
            @Override
            public void confirm(CorrelationData correlationData, boolean ack, String cause) {

//                int msgid = Integer.valueOf(correlationData.getId());

                if (!ack) {
                    sendFailCount++;
                    logger.warn("消息投递失败数量:" + sendFailCount);
                }

            }
        });

        //未正确投递到队列，回调
        //路由键不对 就有可能触发
        rabbitTemplate.setReturnsCallback(new RabbitTemplate.ReturnsCallback() {
            @Override
            public void returnedMessage(ReturnedMessage returnedMessage) {

                returnedMessage.getMessage();
                returnedMessage.getExchange();
                returnedMessage.getRoutingKey();
                logger.warn("消息投递失败");
                logger.warn("Message:" + returnedMessage.getMessage());
                logger.warn("Exchange:" + returnedMessage.getExchange());
                logger.warn("RoutingKey:" + returnedMessage.getRoutingKey());
            }
        });

    }

    @Autowired
    MessageConverter messageConverter;

    @Autowired
    GlobalParameterService globalParameterService;

    @Autowired
    UserPromotionIncomeService promotionIncomeService;


    /**
     * 每日收益 = 签到收益 + 推广收益 + 健享宝余额利息收益 + 产品补贴收益 + 原始股日分红收益 + 健宝家收益
     * 只更新余额
     * 单线程计算jxb余额
     */
    @RabbitListener(queues = Rabbit_JxbIncomeQueueName, containerFactory = "messageListenerContainer")
    public void JxbIncome(List<Message> messageList, Channel channel) throws IOException {

        long threadId = Thread.currentThread().getId();

        logger.info("JxbIncome线程id:" + threadId + ",消息数:" + messageList.size());

        long startTime = System.currentTimeMillis();

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", 1);
        GlobalParameterEntity globalParameter = globalParameterService.getOne(queryWrapper);

        Map<Integer, String> userMap = new HashMap<>();

        List<UserJxbIncomeEntity> jxbIncomeList = new ArrayList<>();
        for (int i = 0; i < messageList.size(); i++) {

            Message msg = messageList.get(i);

            UserJxbIncomeEntity jxbIncome = (UserJxbIncomeEntity) messageConverter.fromMessage(msg);

            jxbIncomeList.add(jxbIncome);


            userMap.put(jxbIncome.getUserId(), null);


            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
        }

        List<SignInEntity> signInList = new ArrayList<>();

        List<Integer> usrids = userMap.keySet().stream().collect(Collectors.toList());

        List<UserInfoEntity> updateUser = userInfoService.listByIds(usrids);


        List<UserInfoEntity> result = updateUser.stream().map(user -> {

            jxbIncomeList.stream().filter(msg -> msg.getUserId().intValue() == user.getId().intValue())

                    .forEach(jxbincome -> {

                        int type = jxbincome.getType();
                        BigDecimal newIncome = jxbincome.getIncome();
                        BigDecimal balance = user.getJxbBalance();

                        jxbincome.setBalance(jxbincome.getBalance());
                        switch (type) {
                            //实时产生的收益在这里处理
                            case Type_SignIn:
                                //在里边更新了user的签到时间，签到
                                SignInEntity signInEntity = realtimeIncome.signInIncome(user, globalParameter, jxbincome.getIncomeTime());
                                //null代表重复签到
                                if (signInEntity != null) {

                                    signInList.add(signInEntity);
                                    //签到的 收益在这里产生的，为了统一代码格式（switch语句后边计算）,将签到收益，放入jxbincome
                                    jxbincome.setIncome(signInEntity.getReward().add(signInEntity.getAdditionalReward()));
                                } else
                                    jxbincome.setIncome(BigDecimal.valueOf(0));

                                user.setJxbBalance(balance.add(jxbincome.getIncome()));
                                break;
                            case Type_Promotion://在支付结算队列里边计算过了推广奖和会员名称
//                                user.setProductIncome(user.get().add(newIncome));

                                user.setJxbBalance(balance.add(jxbincome.getIncome()));
                                break;
                            case Type_Card:
                                user.setCardIncome(user.getCardIncome().add(newIncome));
                                user.setJxbBalance(balance.add(jxbincome.getIncome()));
                                break;
                            case Type_Product:

                                user.setProductIncome(user.getProductIncome().add(newIncome));
                                user.setJxbBalance(balance.add(jxbincome.getIncome()));
                                break;
                            case Type_InitialShare:
                                user.setShareIncome(user.getShareIncome().add(newIncome));
                                user.setJxbBalance(balance.add(jxbincome.getIncome()));
                                break;
                            case Type_JbjIncome:
                                user.setJbjIncome(user.getJbjIncome().add(newIncome));
                                user.setJxbBalance(balance.add(jxbincome.getIncome()));
                                break;
                            case Type_BalanceIncome:


                                BigDecimal jxbIncomRate = globalParameter.getJxbDailyRate();
                                BigDecimal cashRelease = globalParameter.getJxbReleaseRate();
                                //健享宝日收益
                                BigDecimal income = balance.multiply(jxbIncomRate);
                                jxbincome.setIncome(income);

                                //余额加上日收益
                                balance = balance.add(income);

                                if (balance.doubleValue() > 0) {
                                    //释放的金额
                                    BigDecimal cash = balance.multiply(cashRelease);
                                    //余额要减去释放的
                                    user.setJxbBalance(balance.subtract(cash));

                                    rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                                    rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashIncomeRouteKey,
                                            new UserCashIncomeMsg(Cash_Income_Type_Realease, cash, user.getId()));
                                } else {
                                    jxbincome.setIncome(BigDecimal.valueOf(0));
                                }
                                break;
                            default:
                                logger.error(logger + "\n位置的jxb收益:" + jxbincome.getUserId() + ", " + jxbincome.getType() + ", " + jxbincome.getIncome());
                                break;
                        }


                    });
            return user;
        }).collect(Collectors.toList());

        if (signInList.size() > 0)
            signInService.batchInsert(signInList);

        if (jxbIncomeList.size() > 0) {

            List<UserJxbIncomeEntity> jxbincomeres = jxbIncomeList.stream()
                    .filter(item -> item.getType().intValue() == Type_BalanceIncome && item.getIncome().doubleValue() > 0)
                    .collect(Collectors.toList());
            if (jxbincomeres.size() > 0)
                userJxbIncomeService.batchInsert(jxbincomeres);
        }
        if (result.size() > 0)
            userInfoService.batchUpdateJxbIncome(result);

        long endTime = System.currentTimeMillis();
        long cost = endTime - startTime;

        logger.info("处理JxbIncome:" + messageList.size() + "条消息,执行耗时[" + cost + "ms]");

    }

    /**
     * 用户消费 = 个人购买产品 + 个人购买卡 + 个人购买原始股
     * 消费累计业绩
     * 业绩产生奖励
     */
    @RabbitListener(queues = Rabbit_UserCostQueueName, containerFactory = "messageListenerContainer")
    public synchronized void UserCost(List<Message> messageList, Channel channel) throws IOException {

        long threadId = Thread.currentThread().getId();

        logger.info("用户消费线程id:" + threadId + ",消息数:" + messageList.size());

        long startTime = System.currentTimeMillis();

        //所有的用户
        List<UserInfoEntity> allUserList = userInfoService.list();

        List<UserCostMsg> userCostMsgList = new ArrayList<>();

        for (int i = 0; i < messageList.size(); i++) {

            Message msg = messageList.get(i);

            UserCostMsg userCostMsg = (UserCostMsg) messageConverter.fromMessage(msg);

            userCostMsgList.add(userCostMsg);

            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
        }

        Map<Integer, UserInfoEntity> allUserMap = allUserList.stream().collect(Collectors.toMap(item -> item.getId(), item -> item));

        List<UserPromotionIncomeEntity> promotionIncomeList = new ArrayList<>();
        //需要更新的所有用户
        List<UserInfoEntity> updateUserList = realtimeIncome.promotionIncome(userCostMsgList, allUserMap, promotionIncomeList);

        long endTime = System.currentTimeMillis();
        long cost = endTime - startTime;

        //推广记录
        if (promotionIncomeList.size() > 0)
            promotionIncomeService.batchInsert(promotionIncomeList);

        //这里边只更新推广收益 和 会员名称
        if (updateUserList != null && updateUserList.size() > 0)
            userInfoService.batchUpdateAchievement(updateUserList);

        logger.info("处理" + messageList.size() + "条消息,总共消费了" + consumerCount + "条消息：执行耗时[" + cost + "ms]");

    }


    /**
     * 上市股 = 购买原始股送的上市股 + 团队推广一级购买原始股送的上市股
     */
    @RabbitListener(queues = Rabbit_IpoQueueName, containerFactory = "messageListenerContainer")
    public synchronized void Ipo(List<Message> messageList, Channel channel) throws IOException {

        long threadId = Thread.currentThread().getId();

        logger.info("Ipo线程id:" + threadId + ",消息数:" + messageList.size());

        long startTime = System.currentTimeMillis();

        List<UserIpoMsg> userIpoMsgs = new ArrayList<>();

        Map<Integer, String> userMap = new HashMap<>();

        for (int i = 0; i < messageList.size(); i++) {

            Message msg = messageList.get(i);

            UserIpoMsg ipoMsg = (UserIpoMsg) messageConverter.fromMessage(msg);

            userIpoMsgs.add(ipoMsg);

            userMap.put(ipoMsg.getUserId(), null);
            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
        }

        List<Integer> usrids = userMap.keySet().stream().collect(Collectors.toList());

        List<UserInfoEntity> updateUser = userInfoService.listByIds(usrids);


        List<UserInfoEntity> result = updateUser.stream().map(user -> {

            userIpoMsgs.stream().filter(msg -> msg.getUserId() == user.getId().intValue())

                    .forEach(jxbincome -> {

                        user.setIpo(user.getIpo() + jxbincome.getIpoCount());
                        user.setInitialShare(user.getInitialShare() + jxbincome.getInitialShareCount());

                    });
            return user;
        }).collect(Collectors.toList());

        //更新了股份数据
        if (result.size() > 0)
            userInfoService.batchUpdateIpo(result);


        long endTime = System.currentTimeMillis();
        long cost = endTime - startTime;

        logger.info("处理" + messageList.size() + "条消息,总共消费了" + consumerCount + "条消息：执行耗时[" + cost + "ms]");

    }


    //现金收益结算完 计算 , 将现金数据更新到数据库
    @RabbitListener(queues = Rabbit_CashSettlementQueueName, containerFactory = "messageListenerContainer")
    public synchronized void CashSettlementComplete(List<Message> messageList, Channel channel) throws IOException {

        long startTime = System.currentTimeMillis();
        long threadId = Thread.currentThread().getId();

        logger.info("CashSettlement线程id:" + threadId + ",消息数:" + messageList.size());

        List<UserCardEntity> userCardList = new ArrayList<>();
        List<UserShareEntity> userShareList = new ArrayList<>();
        List<UserProductEntity> userProductList = new ArrayList<>();
        List<UserJbjEntity> userJbjList = new ArrayList<>();

        //这里将缴费转换为负数放入jbj收益中去
        List<UserJbjIncomeEntity> jbjIncomeList = new ArrayList<>();
        String baseStr = "\n----------      消费      ----------";
        String usercardInfo = "\n购买卡--->\n";
        String usershareInfo = "\n购买原始股--->\n";
        String userproductInfo = "\n购买产品--->\n";
        String userjbjInfo = "\n健宝家--->\n";
        String incomStr = "\n----------      收益      ----------\n";
        //每行显示数量
        int infoShowCountPer = 2;
        Map<String, String> userMap = new HashMap<>();

        for (int i = 0; i < messageList.size(); i++) {

            Message msg = messageList.get(i);

            Object obj = messageConverter.fromMessage(msg);

            int userid = 0;
            if (obj instanceof UserCardEntity) {


                UserCardEntity entity = (UserCardEntity) obj;
                userid = entity.getUserId();

                if (entity.getPurchaseStatus() == 2)
                    userCardList.add(entity);

                if (userCardList.size() % infoShowCountPer == 0)
                    usercardInfo += (entity.getUserId() + ": " + entity.getCardName() + " " + entity.getPrice() + "\n");
                else
                    usercardInfo += (entity.getUserId() + ": " + entity.getCardName() + " " + entity.getPrice() + "      \n");

                //消费
                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_UserCostRouteKey, new UserCostMsg(Cost_Type_Card, entity.getCardName(), entity.getPrice(), entity.getUserId()));


            } else if (obj instanceof UserProductEntity) {

                UserProductEntity entity = (UserProductEntity) obj;

                userid = entity.getUserId();

                if (entity.getPurchaseStatus() == 2)
                    userProductList.add(entity);

                if (userProductList.size() % infoShowCountPer == 0)
                    userproductInfo += ("用户ID：" + entity.getUserId() + " " + entity.getProductName() + " " + entity.getPrice() + "\n");
                else
                    userproductInfo += ("用户ID：" + entity.getUserId() + ": " + entity.getProductName() + " " + entity.getProductId() + "      \n");

                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_UserCostRouteKey, new UserCostMsg(Cost_Type_Product, entity.getProductName(), entity.getPrice(), entity.getUserId()));

            } else if (obj instanceof UserShareEntity) {

                UserShareEntity entity = (UserShareEntity) obj;

                userid = entity.getUserId();

                if (entity.getPurchaseStatus() == 2)
                    userShareList.add(entity);

                if (userShareList.size() % infoShowCountPer == 0)
                    usershareInfo += ("用户ID：" + entity.getUserId() + ": " + entity.getShareName() + " " + entity.getPrice() + "\n");
                else
                    usershareInfo += ("用户ID：" + entity.getUserId() + ": " + entity.getShareName() + " " + entity.getPrice() + "      \n");

                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_UserCostRouteKey,
                        new UserCostMsg(Cost_Type_Share, entity.getShareName(), entity.getPrice(), entity.getUserId()));


            } else if (obj instanceof UserJbjEntity) {

                UserJbjEntity entity = (UserJbjEntity) obj;
                userid = entity.getUserId();
                userjbjInfo += (entity.getUserId() + ": " + entity.getPrice());

                if (entity.getPurchaseStatus() == 2) {

                    UserJbjIncomeEntity userJbjIncome = new UserJbjIncomeEntity();
                    userJbjIncome.setUserId(userid);
                    userJbjIncome.setIncomeTime(TimeZoneUtil.now());
                    userJbjIncome.setJbjId(entity.getJbjId());
                    userJbjIncome.setIncome(entity.getPrice().negate());

                    jbjIncomeList.add(userJbjIncome);
                    userJbjList.add(entity);

                }
                rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
                rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_UserCostRouteKey,
                        new UserCostMsg(Cost_Type_Jbj, "健宝家缴费", entity.getPrice(), entity.getUserId()));

            } else if (obj instanceof UserCashIncomeMsg) {

                UserCashIncomeMsg entity = (UserCashIncomeMsg) obj;
                if (entity.getType() == Cash_Income_Type_Team)
                    incomStr += (" 团队收益奖励:" + entity.getUserId() + "---" + entity.getCash() + "\n");
                else if (entity.getType() == Cash_Income_Type_Realease)
                    incomStr += ("健享宝余额释放奖励:" + entity.getUserId() + "---" + entity.getCash() + "\n");
                else if (entity.getType() == Cash_Income_Type_Recharge)
                    incomStr += ("充值:" + entity.getUserId() + "---" + entity.getCash() + "\n");
                else if (entity.getType() == Cash_Income_Type_Withdrawal_Fail_Timeout)
                    incomStr += ("提现失败返回:" + entity.getUserId() + "---" + entity.getCash() + "\n");
                userid = entity.getUserId();

            } else if (obj instanceof UserQieziPayEntity) {//这里表示提现，充值放到UserCashIncomeMsg去了

                UserQieziPayEntity entity = (UserQieziPayEntity) obj;
                incomStr += ("提现金额:" + entity.getUserId() + "---" + entity.getMoney() + "元");
                userid = entity.getUserId();

            } else
                logger.warn("");

            if (userid != 0)
                userMap.put(String.valueOf(userid), null);

            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
        }


        List<String> ids = userMap.keySet().stream().toList();


        //有可能会存在不同步，但是最后都会更新正确
        List<BigDecimal> allUserCash = redisUserinfo.getAllUserCash(ids);

        List<UserInfoEntity> userInfoEntities = new ArrayList<>();

        String cashupdateStr = "\n现金余额更新--->\n";
        for (int i = 0; i < ids.size(); i++) {

            UserInfoEntity t = new UserInfoEntity();
            t.setId(Integer.valueOf(ids.get(i)));


            t.setCashBalance(redisUserinfo.getUserCash(ids.get(i)));

            if (i % 4 == 0)
                cashupdateStr += (ids.get(i) + ": " + allUserCash.get(i) + "\n");
            else
                cashupdateStr += (ids.get(i) + ": " + allUserCash.get(i)+" ");

            userInfoEntities.add(t);
        }


        MyLogger.payLogger().info(baseStr + usercardInfo + userproductInfo + usershareInfo + userjbjInfo + incomStr + cashupdateStr);

        //更新现金到数据库
        if (userInfoEntities.size() > 0)
            userInfoService.batchUpdateCash(userInfoEntities);

        //更新记录
        if (userCardList.size() > 0)
            userCardService.batchUpdatePurchaseSucc(userCardList);

        if (userShareList.size() > 0)
            userShareService.batchUpdatePurchaseSucc(userShareList);


        if (userProductList.size() > 0)
            userProductService.batchUpdatePurchaseSucc(userProductList);

        if (userJbjList.size() > 0) {

            jbjIncomeService.batchInsert(jbjIncomeList);
            userJbjService.batchUpdatePurchaseSucc(userJbjList);
        }
        long endTime = System.currentTimeMillis();
        long cost = endTime - startTime;

        logger.info("处理" + messageList.size() + "条消息：执行耗时[" + cost + "ms]");
    }


    //现金增加的都到这个队列处理，这里只更新redis
    @RabbitListener(queues = Rabbit_CashIncomeQueueName, containerFactory = "simpleListenerContainer")
    public void CashIncome(Message msg, Channel channel) throws IOException {


        UserCashIncomeMsg incomeMsg = (UserCashIncomeMsg) messageConverter.fromMessage(msg);
        BigDecimal cash = incomeMsg.getCash();

        String typeStr = incomeMsg.getType() == Cash_Income_Type_Team ? "团队:" : "释放:";
        logger.info("现金收益---" + typeStr + " 用户id:" + incomeMsg.getUserId() + " 金额:" + incomeMsg.getCash());
        //收益
        mRedissonLock.inComeUserCash(incomeMsg.getUserId(), cash);

        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, incomeMsg);
        channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);


    }
    /*** 这里不做处理 全部依靠第三方平台通知
     @Autowired UserQieziPayService userQieziPayService;
     @RabbitListener(queues = Rabbit_QieziCheckQueueName)
     public synchronized void qieziCheck(Message message, Channel channel) throws IOException, InterruptedException {
     long startTime = System.currentTimeMillis();
     long threadId = Thread.currentThread().getId();

     logger.info("qieziCheck线程id:" + threadId );

     UserQieziPayEntity userQieziPayEntity = (UserQieziPayEntity) messageConverter.fromMessage(message);

     QueryWrapper queryWrapper = new QueryWrapper();
     queryWrapper.eq("user_id",userQieziPayEntity.getUserId());
     queryWrapper.eq("appOrderNo",userQieziPayEntity.getAppOrderNo());
     queryWrapper.eq("transaction_type",userQieziPayEntity.getTransactionType());

     UserQieziPayEntity mu = userQieziPayService.getOne(queryWrapper);

     if(mu.getStatus() != 2){//未收到回调通知
     mu.setStatus(3);
     mu.setRemark("系统检测超时");
     userQieziPayService.saveOrUpdate(mu);


     //提现超时冻结的现金
     rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
     rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey,
     new UserCashIncomeMsg(Cash_Income_Type_Withdrawal_Fail_Timeout,mu.getMoney(), mu.getUserId()));

     }

     channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);


     long endTime = System.currentTimeMillis();
     long cost = endTime - startTime;
     logger.info("处理耗时[" + cost + "ms]");
     }
     ******/
}
