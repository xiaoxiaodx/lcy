package com.lcy.lt.config;


import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class MyRabbitConfig {


//    @Autowired
//    RabbitTemplate rabbitTemplate;
//
//    @Autowired
//    ConnectionFactory connectionFactory;

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        return rabbitAdmin;
    }

//    创建监听器，监听队列
    @Bean
    public SimpleRabbitListenerContainerFactory messageListenerContainer(ConnectionFactory connectionFactory){
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        //container.setQueueNames(mqMsgQueues());
//        container.setExposeListenerChannel(true);
        //container.setPrefetchCount(prefetchCount);//设置每个消费者获取的最大的消息数量
//        container.setPrefetchCount(5);
        factory.setConcurrentConsumers(1);//消费者个数
        factory.setConnectionFactory(connectionFactory);
        factory.setBatchListener(true);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);//设置确认模式为手工确认
//        container.setMessageListener(rabbitmqListen);//监听处理类

        factory.setConsumerBatchEnabled(true);
        factory.setBatchSize(100);
        return factory;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory simpleListenerContainer(ConnectionFactory connectionFactory){
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        //container.setQueueNames(mqMsgQueues());
//        container.setExposeListenerChannel(true);
        //container.setPrefetchCount(prefetchCount);//设置每个消费者获取的最大的消息数量
//        container.setPrefetchCount(5);
        factory.setConcurrentConsumers(1);//消费者个数
        factory.setConnectionFactory(connectionFactory);
//        factory.setBatchListener(true);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);//设置确认模式为手工确认
//        container.setMessageListener(rabbitmqListen);//监听处理类

//        factory.setConsumerBatchEnabled(true);
//        factory.setBatchSize(100);
        return factory;
    }

    //创建mq连接
//    @Bean(name = "connectionFactory")
//    public ConnectionFactory connectionFactory() {
//        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
//
//        connectionFactory.setUsername("guest");
//        connectionFactory.setPassword("guest");
//        connectionFactory.setVirtualHost("/");
//        connectionFactory.setPort(31234);
//        connectionFactory.setPublisherConfirms(true);
//
//        return connectionFactory;
//    }


}

