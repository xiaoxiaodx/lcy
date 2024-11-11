package com.lcy.lt.controller;

import com.lcy.lt.entity.TextEntity;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.TextService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/update")
    @ApiOperation("文本信息更新,需要带Id,需要更新的字段填，其余不填")
    public ResponseInfo update(@RequestBody TextEntity textEntity) {



        textService.updateById(textEntity);
        return ResponseInfo.success();

    }

}
