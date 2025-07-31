package com.lcy.lt.service.schedule;


import com.lcy.lt.service.UserInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {


    private Logger log = LoggerFactory.getLogger(ScheduleService.class);

    @Autowired
    UserInfoService userInfoService;





    @Scheduled(cron = "5 0 0 * * ?")
    public void clearIncomeDaily() {



    }


}