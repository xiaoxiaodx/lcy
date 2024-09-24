package com.lcy.lt.controller;

import com.lcy.lt.entity.FudaiEntity;
import com.lcy.lt.entity.ShareholdingEntity;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.ShareholdingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @GetMapping("/info")
    @ApiOperation("原始股信息")
    public ResponseInfo<ShareholdingEntity> info() {
        return ResponseInfo.success(shareholdingService.getById(1));
    }

}
