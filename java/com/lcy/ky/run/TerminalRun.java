package com.lcy.ky.run;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;


@Component
@Order(1)
public class TerminalRun implements CommandLineRunner {


    private Logger log = LoggerFactory.getLogger(TerminalRun.class);


    @Autowired
    RabbitAdmin rabbitAdmin;
//    @Autowired
//    RabbitmqListen rabbitmqListen;

    @Override
    public void run(String... args) throws Exception {

        log.info("-------->>>>>>>>run");
        //createQueue();
//        addListen();
    }

}
