package com.lcy.lt.service.schedule;


import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.*;
import com.lcy.lt.service.*;
import com.lcy.lt.entity.*;
import com.lcy.lt.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class CycleIncomeSettlement {


    Logger logger = LoggerFactory.getLogger(this.getClass());


    DateTimeFormatter df_time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    LicaiService licaiService;
    @Autowired
    ShareholdingService shareholdingService;

    @Autowired
    UserInfoService userInfoService;
    @Autowired
    LicaiIncomeService licaiIncomeService;
    @Autowired
    ShareIncomeService shareIncomeService;

    public void licaiIncome(UserInfoEntity userInfo) {

        int licaiCount = userInfo.getLichaiCount();
        if (licaiCount <= 0)
            return;
        LicaiEntity licaiEntity = licaiService.getById(1);
        int dincome = licaiEntity.getDailyIncome();

        int income = dincome * licaiCount;
        String logbase = "理财产品收益---> 用户:" + userInfo.getName() + "-" + userInfo.getUsername()
                + "  数量:" + licaiCount + "  收益:" + income;

        logger.info(logbase);
        LicaiIncomeEntity licaiIncomeEntity = new LicaiIncomeEntity();
        licaiIncomeEntity.setDayilyIncome(income);
        licaiIncomeEntity.setUserId(userInfo.getId());
        licaiIncomeEntity.setProdcutCount(licaiCount);
        licaiIncomeEntity.setSeekMoney(licaiEntity.getSeedMoney()*licaiCount);
        licaiIncomeService.save(licaiIncomeEntity);
        
        
        userInfoService.updateUserIncome(IncomeConstant.PRODUCT_LICAI,userInfo.getId(), income);


    }

    public void shareIncome(UserInfoEntity userInfo) {

        int shareCount = userInfo.getShareCount();          //总数量
        if(shareCount<=0)
            return;
        ShareholdingEntity shareholdingEntity = shareholdingService.getById(1);
        int dincome = shareholdingEntity.getWeeklyIncome();//单个产品的周收益
        int sharecount_per_product = shareholdingEntity.getShare(); //单个产品的原始股数量
        int p_count = shareCount / sharecount_per_product; //产品数量
        int seek_money = shareholdingEntity.getSeedMoney();


        int income = dincome * p_count;
        String logbase = "原始股产品收益---> 用户:" + userInfo.getName() + "-" + userInfo.getUsername()
                + "  原始股产品数量:" + p_count + "  原始股数量:" + shareCount + "  收益:" + income;

        logger.info(logbase);
        ShareIncomeEntity shareIncomeEntity = new ShareIncomeEntity();
        shareIncomeEntity.setWeeklyIncome(income);
        shareIncomeEntity.setUserId(userInfo.getId());
        shareIncomeEntity.setProdcutCount(p_count);
        shareIncomeEntity.setShareCount(shareCount);
        shareIncomeEntity.setSeekMoney(seek_money * p_count);
        shareIncomeService.save(shareIncomeEntity);
        

        //更新可提现余额
        userInfoService.updateUserIncome(IncomeConstant.PRODUCT_SHARE,userInfo.getId(), income);
    }


    public void clearIncomeDaily(){

        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();

        updateWrapper.set("fudai_income_daily", 0);
        updateWrapper.set("lichai_income_daily", 0);
        updateWrapper.set("share_income_daily", 0);

        userInfoService.update(null,updateWrapper);
    }


}
