package com.lcy.lt.controller;

import com.lcy.lt.entity.FudaiEntity;
import com.lcy.lt.entity.ImageEntity;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.FudaiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@RestController
@RequestMapping("/fudai")
@Api(tags = "福袋")
public class FudaiController {

    @Autowired
    FudaiService fudaiService;


    @GetMapping("/info")
    @ApiOperation("福袋信息")
    public ResponseInfo<FudaiEntity> info() {
        return ResponseInfo.success(fudaiService.getById(1));
    }


}
