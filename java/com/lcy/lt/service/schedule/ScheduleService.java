package com.lcy.lt.service.schedule;


import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.*;
import com.lcy.lt.service.*;
import com.lcy.lt.entity.UserInfoEntity;
import com.lcy.lt.service.GlobalParameterService;
import com.lcy.lt.service.UserInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScheduleService {


    private Logger log = LoggerFactory.getLogger(ScheduleService.class);

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    CycleIncomeSettlement incomeSettlement;


    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    GlobalParameterService globalParameterService;

    @Autowired
    SignInService signInService;


    @Scheduled(cron = "5 0 0 * * ?")
    public void clearIncomeDaily() {

        incomeSettlement.clearIncomeDaily();

        List<UserInfoEntity> allUser = userInfoService.list();

        allUser.stream().forEach(item -> {

            List<SignInEntity> slist = signInService.signBeforedays(item.getId(), 1);
            if (slist == null || slist.size() == 0) {

                UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id",item.getId());
                updateWrapper.set("signin_lasts_days", 0);

                userInfoService.update(null,updateWrapper);

            }
        });

    }

    /**
     * 结算理财日收益
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void dailyInome() {

        log.info("\n*****************开始记录收益数据****************\n");

        //查询用户财产信息
        List<UserInfoEntity> allUser = userInfoService.list();
        for (int i = 0; i < allUser.size(); i++) {

            UserInfoEntity u = allUser.get(i);
            incomeSettlement.licaiIncome(u);

            incomeSettlement.fundIncome(u);
        }
    }

    /**
     * 结算原始股周收益
     */
    @Scheduled(cron = "0 0 2 * * FRI")
    public void weeklyIncome() {

        log.info("\n*****************开始记录收益数据****************\n");

        //查询用户财产信息
        List<UserInfoEntity> allUser = userInfoService.list();
        for (int i = 0; i < allUser.size(); i++) {

            UserInfoEntity u = allUser.get(i);
            incomeSettlement.shareIncome(u);

        }
    }

}