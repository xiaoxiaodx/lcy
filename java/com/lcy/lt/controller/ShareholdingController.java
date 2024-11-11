package com.lcy.lt.controller;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.FudaiEntity;
import com.lcy.lt.entity.RedisUserInfoEntity;
import com.lcy.lt.entity.ShareholdingEntity;
import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.ShareholdingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 股权 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@RestController
@RequestMapping("/shareholding")
@Api(tags = "原始股")
public class ShareholdingController {

    @Autowired
    ShareholdingService shareholdingService;

    @Autowired
    RedisUserinfo redisUserinfo;
    @GetMapping("/info")
    @ApiOperation("原始股信息")
    public ResponseInfo<ShareholdingEntity> info() {
        return ResponseInfo.success(shareholdingService.getById(1));
    }


    @GetMapping("/updateInventory")
    @ApiOperation("余量更新")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "数量", name = "count", dataType = "Integer", paramType = "query", required = true)
    })
    public ResponseInfo info(HttpServletRequest request,
                             @RequestParam("count") @NotNull(message = "count不能为空") Integer count) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        UpdateWrapper<ShareholdingEntity> updateWrapper = new UpdateWrapper();
        updateWrapper.set("inventory",count);
        return ResponseInfo.success(shareholdingService.update(null,updateWrapper));

    }

}
