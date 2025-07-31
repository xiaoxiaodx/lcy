package com.lcy.lt.run;


import com.lcy.lt.entity.MyTimer;
import com.lcy.lt.service.schedule.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;


@Component
@Order(1)
public class TerminalRun implements CommandLineRunner {


    private Logger log = LoggerFactory.getLogger(TerminalRun.class);


    @Autowired
    MyTimer myTimer;

    @Autowired
    ScheduleService service;
    @Override
    public void run(String... args) throws Exception {

        log.info("-------->>>>>>>>run");
//        service.cycleSettlement();

//        service.dailyInome();
//        service.weeklyIncome();


        myTimer.start();
    }

}
