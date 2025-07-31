package com.lcy.lt.controller;

import com.lcy.lt.entity.ControllerEntity;
import com.lcy.lt.entity.MyTimer;
import com.lcy.lt.entity.RedisUserInfoEntity;
import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.ControllerService;
import com.lcy.lt.utils.AccessLimit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-11-11
 */
@RestController
@Api(tags = "控制")
@RequestMapping("/controller")
public class ControllerController {

    @Autowired
    RedisUserinfo redisUserinfo;

    @Autowired
    ControllerService controllerService;

    @PostMapping("/set")
    @ApiOperation("设置(未设置的参数不填)")
    @AccessLimit(apiTokenCycle = 3)
    public ResponseInfo<ControllerEntity> set(HttpServletRequest request,
                            @RequestBody ControllerEntity controller) {
        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        if (controller.getBigOrSmall() != null && controller.getBigOrSmall().compareTo("大") != 0
                && controller.getBigOrSmall().compareTo("小") != 0) {
            return ResponseInfo.fail("bigOrSmall 只能输入 '大' 或 '小'");
        }

        if (controller.getSingleOrDouble() != null && controller.getSingleOrDouble().compareTo("单") != 0
                && controller.getSingleOrDouble().compareTo("双") != 0) {
            return ResponseInfo.fail("singleOrDouble 只能输入 '单' 或 '双'");
        }

        if (controller.getN1() == null && controller.getN2() == null && controller.getN3() == null) {

        } else if (controller.getN1() != null && controller.getN2() != null && controller.getN3() != null) {
        } else {
            return ResponseInfo.fail("n1 n2 n3 只能都为空或都不为空");
        }


        if (controller.getN1() != null && (controller.getN1() < 0
                || controller.getN1() > 9)) {
            return ResponseInfo.fail("n1 0-9");
        }
        if (controller.getN2() != null && (controller.getN2() < 0
                || controller.getN2() > 9)) {
            return ResponseInfo.fail("n2 0-9");
        }
        if (controller.getN3() != null && (controller.getN3() < 0
                || controller.getN3() > 9)) {
            return ResponseInfo.fail("n3 0-9");
        }

        if (controller.getIsBaozi() != null && controller.getIsBaozi() != 0
                && controller.getIsBaozi() != 1) {
            return ResponseInfo.fail("isBaozi 0 or 1");
        }


        if (MyTimer.countdown_remain <= 10)
            return ResponseInfo.fail("开奖前10秒钟禁止修改!");
        if (MyTimer.countdown_remain > MyTimer.COUNTDOWN_MAX - 5)
            return ResponseInfo.fail("开奖后5秒钟禁止修改!");

        MyTimer.ctr_n1 = controller.getN1();
        MyTimer.ctr_n2 = controller.getN2();
        MyTimer.ctr_n3 = controller.getN3();
        MyTimer.ctr_big_or_small = controller.getBigOrSmall();
        MyTimer.ctr_isbaozi = controller.getIsBaozi();
        MyTimer.ctr_single_or_double = controller.getSingleOrDouble();

        controller.setControllerId(loginusr.getId());
        controller.setControllerName(loginusr.getName());
        controllerService.save(controller);

        return ResponseInfo.success(controller);
    }

}
