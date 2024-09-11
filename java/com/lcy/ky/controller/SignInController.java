package com.lcy.ky.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.lcy.ky.entity.RedisUserInfoEntity;
import com.lcy.ky.entity.SignInEntity;
import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.entity.UserJxbIncomeEntity;
import com.lcy.ky.rabbitmq.RealtimeIncome;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.SignInService;
import com.lcy.ky.utils.TimeZoneUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static com.lcy.ky.entity.UserJxbIncomeEntity.Type_SignIn;
import static com.lcy.ky.rabbitmq.RabbitmqListen.*;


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

    @Autowired
    RealtimeIncome realtimeIncome;
    @Autowired
    RabbitTemplate rabbitTemplate;
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @GetMapping("/done")
    @ApiOperation("签到，已签到的前端禁止发请求")
    public ResponseInfo done(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        LocalDateTime now = TimeZoneUtil.now();

        if(!redisUserinfo.isSign(token)){
            logger.info("签到:" + now.getYear() + "-" + now.getMonthValue() + "-" + now.getDayOfMonth());
        }else
            return ResponseInfo.fail("已签到");


        //收益发送给rabbitmq去处理
        UserJxbIncomeEntity userJxbIncomeEntity = new UserJxbIncomeEntity();
        userJxbIncomeEntity.setUserId(loginusr.getId());
        userJxbIncomeEntity.setType(Type_SignIn);
        userJxbIncomeEntity.setIncomeTime(TimeZoneUtil.now());
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_JxbIncomeRouteKey, userJxbIncomeEntity);


        return ResponseInfo.success();
    }


    @GetMapping("/monthlist")
    @ApiOperation("签到月列表")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "年", name = "year", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "月", name = "month", dataType = "Integer", paramType = "query", required = true)}
    )
    public ResponseInfo monthlist(HttpServletRequest request, @RequestParam Integer year,Integer month) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        return ResponseInfo.success(signInService.monthList(loginusr.getId(),year,month));
    }

}
