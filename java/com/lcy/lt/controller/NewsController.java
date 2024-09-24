package com.lcy.lt.controller;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.FudaiEntity;
import com.lcy.lt.entity.NewsEntity;
import com.lcy.lt.entity.RedisUserInfoEntity;
import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.NewsService;
import com.lcy.lt.utils.AccessLimit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-09-21
 */
@RestController
@RequestMapping("/news")
@Api(tags = "新闻")
public class NewsController {

    @Autowired
    NewsService newsService;
    @Autowired
    RedisUserinfo redisUserinfo;

    @GetMapping("/list")
    @ApiOperation("列表")
    public ResponseInfo<List<NewsEntity>> info() {
        return ResponseInfo.success(newsService.list());
    }


    @GetMapping("/read")
    @ApiOperation("读一次（点击一次）")
    @AccessLimit(apiTokenCycle = 1)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "新闻唯一id", name = "id", dataType = "Integer", paramType = "query", required = true)
    })
    public ResponseInfo read(HttpServletRequest request,
                             @RequestParam("id") Integer id) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        NewsEntity newsEntity = newsService.getById(id);

        UpdateWrapper<NewsEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("read_count", newsEntity.getReadCount() + 1);
        newsService.update(null, updateWrapper);

        return ResponseInfo.success();
    }

    @PostMapping("/insert")
    @ApiOperation("添加新闻")
    public ResponseInfo purchaseLicai(HttpServletRequest request, @RequestBody NewsEntity newsEntity) {


        return ResponseInfo.success(newsService.save(newsEntity));

    }

    @GetMapping("/delete")
    @ApiOperation("删除新闻")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "新闻唯一id", name = "id", dataType = "Integer", paramType = "query", required = true)
    })
    public ResponseInfo delete(HttpServletRequest request,
                               @RequestParam("id") Integer id) {


        return ResponseInfo.success(newsService.removeById(id));

    }


}
