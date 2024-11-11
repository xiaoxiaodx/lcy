package com.lcy.lt.controller;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.IncomeConstant;
import com.lcy.lt.entity.RedisUserInfoEntity;
//import com.lcy.lt.rabbitmq.RealtimeIncome;
import com.lcy.lt.entity.SignInEntity;
import com.lcy.lt.entity.UserInfoEntity;

import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.SignInService;
import com.lcy.lt.service.UserInfoService;
import com.lcy.lt.utils.TimeZoneUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;



/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@RestController
@RequestMapping("/signIn")
@Api(tags = "签到")
public class SignInController {


    @Autowired
    RedisUserinfo redisUserinfo;

    @Autowired
    SignInService signInService;

    //    @Autowired
//    RealtimeIncome realtimeIncome;


    @Autowired
    UserInfoService userInfoService;




    Logger logger = LoggerFactory.getLogger(this.getClass());

    @GetMapping("/done")
    @ApiOperation("签到，已签到的前端禁止发请求")
    public ResponseInfo done(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        LocalDateTime now = TimeZoneUtil.now();

        if (!redisUserinfo.isSign(String.valueOf(loginusr.getId()))) {

            logger.info("签到:" + now.getYear() + "-" + now.getMonthValue() + "-" + now.getDayOfMonth());
            SignInEntity signInEntity = new SignInEntity();
            signInEntity.setReward(BigDecimal.valueOf(2));
            signInEntity.setUserId(loginusr.getId());

            signInService.save(signInEntity);

            userInfoService.updateUserIncome(IncomeConstant.SIGN,loginusr.getId(),2);
        } else
            return ResponseInfo.fail("已签到");

        return ResponseInfo.success();
    }


    @GetMapping("/monthlist")
    @ApiOperation("签到月列表")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "年", name = "year", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "月", name = "month", dataType = "Integer", paramType = "query", required = true)}
    )
    public ResponseInfo monthlist(HttpServletRequest request, @RequestParam Integer year, Integer month) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        return ResponseInfo.success(signInService.monthList(loginusr.getId(), year, month));
    }

}
