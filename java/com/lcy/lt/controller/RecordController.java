package com.lcy.lt.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcy.lt.entity.MyTimer;
import com.lcy.lt.entity.RecordEntity;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.RecordService;
import com.lcy.lt.utils.AccessLimit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-11-11
 */
@RestController
@RequestMapping("/record")
@Api(tags = "记录")
public class RecordController {

    @Autowired
    RecordService recordService;
    @GetMapping("/page")
    @ApiOperation("分页查询")
    @AccessLimit(apiCycle = 1)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "查询页", name = "current", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "每页数量", name = "pageSize", dataType = "Integer", paramType = "query", required = true),
   })
    @Validated
    public ResponseInfo<List<RecordEntity>> page(HttpServletRequest request,
                                                 @RequestParam("current") @Min (value = 1,message = "最小页为1")@NotBlank(message = "请输入页码") Integer current,
                                                 //@Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "新的密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
                                                 @RequestParam("pageSize") @NotBlank(message = "请输入页大小") Integer pageSize){



        QueryWrapper<RecordEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");
        queryWrapper.last("limit "+(current-1)*pageSize+","+pageSize);

        return ResponseInfo.success(recordService.list(queryWrapper));

    }

    @GetMapping("/reward")
    @ApiOperation("开奖(前端定时查询，开奖前35s该返回数据会置空)")
    @AccessLimit(apiCycle = 1)
    public ResponseInfo<RecordEntity> reward(HttpServletRequest request){


        if(MyTimer.countdown_remain < 35)
            return ResponseInfo.success(new RecordEntity());

        QueryWrapper<RecordEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id").last("LIMIT 1");
        RecordEntity entity = recordService.getOne(queryWrapper);


        return ResponseInfo.success(entity);

    }


}



