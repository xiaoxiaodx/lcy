package com.lcy.lt.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.lt.entity.MyTimer;
import com.lcy.lt.entity.RecordEntity;
import com.lcy.lt.entity.RedisUserInfoEntity;
import com.lcy.lt.entity.TextEntity;
import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.TextService;
import com.lcy.lt.utils.AccessLimit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-11-18
 */
@RestController
@RequestMapping("/text")
@Api(tags = "文本")
public class TextController {

    @Autowired
    RedisUserinfo redisUserinfo;
    @Autowired
    TextService textService;

    @GetMapping("/list")
    @ApiOperation("所有文本")
    @AccessLimit(apiCycle = 1)
    public ResponseInfo<List<TextEntity>> list(HttpServletRequest request) {
        return ResponseInfo.success(textService.list());
    }

    @PostMapping("/saveOrUpdate")
    @ApiOperation("新增或更新文本,新增则id不填,修改id必填")
    @AccessLimit(apiCycle = 1)
    public ResponseInfo list(HttpServletRequest request, @RequestBody TextEntity textEntity) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");
        return ResponseInfo.success(textService.saveOrUpdate(textEntity));

    }

}
