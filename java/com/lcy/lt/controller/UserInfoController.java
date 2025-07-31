package com.lcy.lt.controller;


import com.lcy.lt.entity.*;


import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.*;
import com.lcy.lt.utils.AccessLimit;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@RestController
@RequestMapping("/user")
@Api(tags = "我的")
@Validated
public class UserInfoController {


    @Autowired
    RedisUserinfo redisUserinfo;

    @Autowired
    UserInfoService userInfoService;



//    @PostMapping("/info")
//    @ApiOperation("基础信息")
//    public ResponseInfo<UserInfoEntity> info(HttpServletRequest request) {
//
//        String token = request.getHeader("token");
//
//        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
//
//        if (loginusr == null)
//            return ResponseInfo.fail("用户不存在");
//
//
//        UserInfoEntity user = userInfoService.getById(loginusr.getId());
//
//
//        String code = String.format("%05d", 95823 + user.getId());
//        user.setInvitationCode(code);
//
//        return ResponseInfo.success(user);
//    }



    @GetMapping("/clear")
    @ApiOperation("清除缓存")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "密码", name = "pwd", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "重复密码", name = "repwd", dataType = "Stirng", paramType = "query", required = true),
    })
    @AccessLimit(apiCycle = 1)
    @Validated
    public ResponseInfo clear(HttpServletRequest request,
                                 @RequestParam("pwd") @NotBlank(message = "请输入密码") String pwd,
                                 @RequestParam("repwd") @NotBlank(message = "请输入重复密码") String repwd) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        if (pwd.compareTo(repwd) != 0)
            return ResponseInfo.fail("密码不一致");

        //清除数据




        return ResponseInfo.success();

    }
    @GetMapping("/countdown")
    @ApiOperation("倒计时")
    @AccessLimit(apiCycle = 1,apiMaxCount = 2)
    public ResponseInfo<Long> countdown(HttpServletRequest request) {

        return ResponseInfo.success(MyTimer.countdown_remain);

    }



}
