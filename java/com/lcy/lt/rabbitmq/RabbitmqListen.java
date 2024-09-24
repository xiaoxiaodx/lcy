//package com.lcy.lt.rabbitmq;
//
//
//import com.lcy.lt.entity.*;
//
//import com.lcy.lt.redis.RedisUserinfo;
//import com.lcy.lt.redis.redisson.MyRedissonLock;
//import com.lcy.lt.service.*;
//import com.lcy.lt.service.schedule.CycleIncomeSettlement;
//import com.lcy.lt.service.*;
//import com.rabbitmq.client.Channel;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.amqp.core.*;
//import org.springframework.amqp.core.Queue;
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
//import org.springframework.amqp.rabbit.connection.CorrelationData;
//import org.springframework.amqp.rabbit.core.RabbitAdmin;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.amqp.support.converter.MessageConverter;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.PostConstruct;
//import java.io.IOException;
//import java.util.*;
//
//
//@Component
//public class RabbitmqListen {
//
//
//    static public final String Rabbit_ExchangeName = "com.lcy.lt";
//
//    static public final String Rabbit_Delay_Exchange_Name = "com.lcy.lt.delay";
//    static public final String Rabbit_JxbIncomeQueueName = "JxbIncome";
//    static public final String Rabbit_JxbIncomeRouteKey = "com.lcy.lt.jxbIncome";
//
//    static public final String Rabbit_IpoQueueName = "IpoIncome";
//    static public final String Rabbit_IpoIncomeRouteKey = "com.lcy.lt.ipoIncome";
//
//    //用户交易
//    static public final String Rabbit_UserWithdrawalBalanceQueueName = "UserWithdrawalBalance";
//    static public final String Rabbit_UserWithdrawalBalanceRouteKey = "com.lcy.lt.UserWithdrawalBalance";
//
//    //第三方支付
//    static public final String Rabbit_FudaiIncomeQueueName = "FudaiIncome";
//    static public final String Rabbit_FudaiIncomeRouteKey = "com.lcy.lt.FudaiReward";
//    //现金收益
//    static public final String Rabbit_FudaiActiveCountQueueName = "FudaiActiveCount";
//    static public final String Rabbit_FudaiActiveCountRouteKey = "com.lcy.lt.FudaiActiveCount";
//
//
//    //代表现金结算完成， 分别是购买支出结算 和 收益奖励结算
//    static public final String Rabbit_CashSettlementQueueName = "CashSettlementCompleted";
//    static public final String Rabbit_CashSettlementRouteKey = "com.lcy.lt.cashsettlementcompleted";
//
//
//    @Autowired
//    RedisUserinfo redisUserinfo;
//    @Autowired
//    RabbitTemplate rabbitTemplate;
//
//    @Autowired
//    UserInfoService userInfoService;
//
//    @Autowired
//    SignInService signInService;
//
//    //    @Autowired
////    RealtimeIncome realtimeIncome;
//    @Autowired
//    CycleIncomeSettlement cycleIncomeSettlement;
//
//
//    @Autowired
//    MyRedissonLock mRedissonLock;
//    private final Logger logger = LoggerFactory.getLogger(this.getClass());
//
//    static int sendFailCount  = 0;
//    @Autowired
//    RabbitAdmin rabbitAdmin;
//    @Autowired
//    MessageConverter messageConverter;
//
//
//    @Autowired
//    FudaiService fudaiService;
//    @Autowired
//    LicaiService licaiService;
//    @Autowired
//    ShareholdingService shareholdingService;
//
//    void createNormalQueue() {
//        //创建一个用于提现结构获取的消息队列
//        //创建交换机
//        //Exchange exchange = new DirectExchange("zp.hb",true,false);
//        logger.info("-------->>>>>>>>开始创建交换机");
//        Exchange exchange = new DirectExchange(
//                Rabbit_ExchangeName,
//                true,
//                false
//        );
//
//        rabbitAdmin.declareExchange(exchange);
//
//        logger.info("-------->>>>>>>>开始创建消息队列");
//        Queue FudaiActiveCount = new Queue(Rabbit_FudaiActiveCountQueueName);
//        rabbitAdmin.declareQueue(FudaiActiveCount);
//        rabbitAdmin.declareBinding(BindingBuilder.bind(FudaiActiveCount).to(exchange).with(Rabbit_FudaiActiveCountRouteKey).and(null));
//
//        Queue UserWithdrawalBalance = new Queue(Rabbit_UserWithdrawalBalanceQueueName);
//        rabbitAdmin.declareQueue(UserWithdrawalBalance);
//        rabbitAdmin.declareBinding(BindingBuilder.bind(UserWithdrawalBalance).to(exchange).with(Rabbit_UserWithdrawalBalanceRouteKey).and(null));
//
//
//        Queue FudaiReward = new Queue(Rabbit_FudaiIncomeQueueName);
//        rabbitAdmin.declareQueue(FudaiReward);
//        rabbitAdmin.declareBinding(BindingBuilder.bind(FudaiReward).to(exchange).with(Rabbit_FudaiIncomeRouteKey).and(null));
//
////
////        Queue queuePaySucc = new Queue(Rabbit_CashSettlementQueueName);
////        rabbitAdmin.declareQueue(queuePaySucc);
////        rabbitAdmin.declareBinding(BindingBuilder.bind(queuePaySucc).to(exchange).with(Rabbit_CashSettlementRouteKey).and(null));
////
////
////        Queue queueCashInome = new Queue(Rabbit_CashIncomeQueueName);
////        rabbitAdmin.declareQueue(queueCashInome);
////        rabbitAdmin.declareBinding(BindingBuilder.bind(queueCashInome).to(exchange).with(Rabbit_CashIncomeRouteKey).and(null));
//
//
//        logger.info("-------->>>>>>>>执行完成");
//    }
//
//    //
////
//    @PostConstruct
//    public void init() {
//        createNormalQueue();
//        //createDelayQueue();
//
//        rabbitTemplate.setConfirmCallback(new RabbitTemplate.ConfirmCallback() {
//            @Override
//            public void confirm(CorrelationData correlationData, boolean ack, String cause) {
//
////                int msgid = Integer.valueOf(correlationData.getId());
//
//                if (!ack) {
//                    sendFailCount++;
//                    logger.warn("消息投递失败数量:" + sendFailCount);
//                }
//
//            }
//        });
//
//        //未正确投递到队列，回调
//        //路由键不对 就有可能触发
//        rabbitTemplate.setReturnsCallback(new RabbitTemplate.ReturnsCallback() {
//            @Override
//            public void returnedMessage(ReturnedMessage returnedMessage) {
//
//                returnedMessage.getMessage();
//                returnedMessage.getExchange();
//                returnedMessage.getRoutingKey();
//                logger.warn("消息投递失败");
//                logger.warn("Message:" + returnedMessage.getMessage());
//                logger.warn("Exchange:" + returnedMessage.getExchange());
//                logger.warn("RoutingKey:" + returnedMessage.getRoutingKey());
//            }
//        });
//
//    }
//
//
//    /***
//     *
//     *
//     *  由于在提现时需要立马扣除余额，如果事后失败则需要回复，因此为了减少锁的使用
//     *  将余额变更在2个地方处理，也只需要在这2个地方上锁
//     *      一个在提现操作: 上锁 -> 减少余额
//     *      一个在本队列:   上锁 -> 增加余额（恢复提现减少的值 和 分红增加的值）
//     *
//     */
//    @RabbitListener(queues = Rabbit_UserWithdrawalBalanceQueueName, containerFactory = "messageListenerContainer")
//    public synchronized void UserWithdrawalBalance(List<Message> messageList, Channel channel) throws IOException {
//
//        long threadId = Thread.currentThread().getId();
//
//        logger.info("可提现余额线程:" + threadId + ",消息数:" + messageList.size());
//
//        long startTime = System.currentTimeMillis();
//
//        for (int i = 0; i < messageList.size(); i++) {
//
//            Message msg = messageList.get(i);
//
//            UserInfoChange uc = (UserInfoChange) messageConverter.fromMessage(msg);
//            userInfoService.updateUserIncome(uc.getUserId(), uc.getChangeMoney());
//            logger.info(uc.getDes());
//            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
//        }
//        long endTime = System.currentTimeMillis();
//        long cost = endTime - startTime;
//        logger.info("处理" + messageList.size() + "条消息,执行耗时[" + cost + "ms]");
//
//    }
//
//    @RabbitListener(queues = Rabbit_FudaiIncomeQueueName, containerFactory = "messageListenerContainer")
//    public synchronized void FudaiReward(List<Message> messageList, Channel channel) throws IOException {
//
//        long threadId = Thread.currentThread().getId();
//        logger.info("福袋累计奖励线程:" + threadId + ",消息数:" + messageList.size());
//        long startTime = System.currentTimeMillis();
//
//        for (int i = 0; i < messageList.size(); i++) {
//
//            Message msg = messageList.get(i);
//
//            UserInfoChange uc = (UserInfoChange) messageConverter.fromMessage(msg);
//            userInfoService.updateUserFudaiIncome(uc.getUserId(), (int)uc.getChangeMoney());
//            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
//        }
//        long endTime = System.currentTimeMillis();
//        long cost = endTime - startTime;
//        logger.info("处理" + messageList.size() + "条消息,执行耗时[" + cost + "ms]");
//    }
//
//    @RabbitListener(queues = Rabbit_FudaiActiveCountQueueName, containerFactory = "messageListenerContainer")
//    public synchronized void FudaiActiveCount(List<Message> messageList, Channel channel) throws IOException {
//
//        long threadId = Thread.currentThread().getId();
//        logger.info("福袋激活数量线程:" + threadId + ",消息数:" + messageList.size());
//        long startTime = System.currentTimeMillis();
//
//        for (int i = 0; i < messageList.size(); i++) {
//
//            Message msg = messageList.get(i);
//
//            UserInfoChange uc = (UserInfoChange) messageConverter.fromMessage(msg);
//            userInfoService.updateUserFudaiActiveCount(uc.getUserId(), (Integer) uc.getChangeCount());
//            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
//        }
//        long endTime = System.currentTimeMillis();
//        long cost = endTime - startTime;
//        logger.info("处理" + messageList.size() + "条消息,执行耗时[" + cost + "ms]");
//    }
//}
