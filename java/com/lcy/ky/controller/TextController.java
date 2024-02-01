package com.lcy.ky.controller;

import com.lcy.ky.entity.ImageEntity;
import com.lcy.ky.entity.TextEntity;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.TextService;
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
 * @since 2024-01-29
 */
@RestController
@RequestMapping("/text")
@Api(tags = "文本信息")
public class TextController {


    @Autowired
    TextService textService;

    @GetMapping("/info")
    @ApiOperation("所有的文本信息")
    public ResponseInfo<List<TextEntity>> info() {

        return ResponseInfo.success(textService.list());

    }

}
