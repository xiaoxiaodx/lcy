package com.lcy.ky.controller;

import com.lcy.ky.entity.ImageEntity;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.ImageService;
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
@RequestMapping("/image")
@Api(tags = "图片")
public class ImageController {


    @Autowired
    ImageService imageService;

    @GetMapping("/info")
    @ApiOperation("所有的图片信息")
    public ResponseInfo<List<ImageEntity>> info() {
        return ResponseInfo.success(imageService.list());
    }


    @GetMapping("/banner")
    @ApiOperation("轮播图")
    public ResponseInfo<List<ImageEntity>> banner() {
        return ResponseInfo.success(imageService.banner());
    }

    @GetMapping("/onlineCustomerService")
    @ApiOperation("在线客服")
    public ResponseInfo<List<ImageEntity>> onlineCustomerService() {
        return ResponseInfo.success(imageService.onlineCustomerService());
    }
}
