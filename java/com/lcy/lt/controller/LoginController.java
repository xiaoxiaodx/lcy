package com.lcy.lt.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.lt.entity.LoginUser;
import com.lcy.lt.entity.MyTimer;
import com.lcy.lt.entity.RedisUserInfoEntity;
import com.lcy.lt.entity.UserInfoEntity;
import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.UserInfoService;
import com.lcy.lt.utils.AccessLimit;
import com.lcy.lt.utils.RegUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.io.IOException;

@RestController
@Api(tags = "登录接口")
@Validated
public class LoginController {

    Logger logger = LoggerFactory.getLogger(Class.class.getName());


    @Autowired
    UserInfoService userInfoService;

    @Autowired
    RedisUserinfo redisUserinfo;
//    @GetMapping("/verifyCode")
//    @ApiOperation("验证码")
//    public void verifyCode(HttpServletRequest request, HttpServletResponse resp) throws IOException {
//        VerificationCode code = new VerificationCode();
//        BufferedImage image = code.getImage();
//        String text = code.getText();
//        HttpSession session = request.getSession(true);
//
//        logger.info("verifyCode:"+text);
//        session.setAttribute("verify_code", text);
//        VerificationCode.output(image,resp.getOutputStream());
//    }

    @PostMapping("/doLogin")
    @ApiOperation("登录")
    @AccessLimit(apiCycle = 1)
    public ResponseInfo<UserInfoEntity> doLogin(@RequestBody LoginUser userInfo) throws IOException {
        //登录已由spring security 控制，这里只是为了显示swagger接口
        return ResponseInfo.fail(new UserInfoEntity());
    }


    @PostMapping("/doLogout")
    @ApiOperation("登出")
    @AccessLimit(apiCycle = 1)
    public ResponseInfo doLogout() {
        //登录已由spring security 控制，这里只是为了显示swagger接口
        return ResponseInfo.success();
    }

//    public static final String REGEX_PASSWORD_STRENGTH_BASIC = "^(?![0-9]+$)(?![a-zA-Z]+$).{1,}$";
//
//    //    @Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
//    @GetMapping("/regist")
//    @ApiOperation("注册")
//    @ApiImplicitParams({
//            @ApiImplicitParam(value = "密码", name = "password", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "重复密码", name = "repeatPassword", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "姓名", name = "name", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "手机号码", name = "phone", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "身份证号", name = "idCard", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "邀请码", name = "invitation_code", dataType = "Stirng", paramType = "query", required = true),
//    })
//    public ResponseInfo regist(
//            @RequestParam("password")
//            //@Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
//            @NotBlank(message = "密码不能为空") String password,
//            @RequestParam("repeatPassword") @NotBlank(message = "请输入重复密码") String repeatPassword,
//            @RequestParam("name") @NotBlank(message = "请输入姓名") String name,
//            @RequestParam("phone") @NotBlank(message = "请输入姓名手机号") String phone,
//            @RequestParam("idCard") @NotBlank(message = "请输入身份证号") String idCard,
//            @RequestParam("invitation_code") @NotBlank(message = "请输入邀请码") String invitationCode) {
//
//
//        if (!RegUtils.checkIdCard(idCard))
//            return ResponseInfo.fail("非法身份证号码");
//        if (!RegUtils.checkPhone(phone))
//            return ResponseInfo.fail("非法手机号码");
//
//        if (password.compareTo(repeatPassword) != 0)
//            return ResponseInfo.fail("密码不一致");
//
//        Integer uid = Integer.valueOf(invitationCode);
//
//        UserInfoEntity parent = userInfoService.getById(uid-95823);
//        if (parent == null)
//            return ResponseInfo.fail("邀请码错误");
//
//
//        QueryWrapper usernameQuery = new QueryWrapper<>();
//        usernameQuery.eq("username", phone);
//        UserInfoEntity userInfoEntity = userInfoService.getOne(usernameQuery);
//        if (userInfoEntity != null)
//            return ResponseInfo.fail("用户已存在");
//
//        userInfoEntity = new UserInfoEntity();
//        userInfoEntity.setUsername(phone);
//        userInfoEntity.setName(name);
//        userInfoEntity.setIdCard(idCard);
//        userInfoEntity.setPhone(phone);
//        userInfoEntity.setParentId(parent.getId());
//        userInfoEntity.setPassword(password);
//
//
//        return ResponseInfo.success(userInfoService.save(userInfoEntity));
//
//    }

//
//    @GetMapping("/modify")
//    @ApiOperation("修改密码")
//    @ApiImplicitParams({
//            @ApiImplicitParam(value = "密码", name = "password", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "重复密码", name = "repeatPassword", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "姓名", name = "name", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "手机号码", name = "phone", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "身份证号", name = "idCard", dataType = "Stirng", paramType = "query", required = true)
//    })
//    @Validated
//    public ResponseInfo modify(
//            @RequestParam("password") @NotBlank(message = "请输入密码")
//            //@Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
//            String password,
//            @RequestParam("repeatPassword") @NotBlank(message = "请输入重复密码") String repeatPassword,
//            @RequestParam("name") @NotBlank(message = "请输入姓名") String name,
//            @RequestParam("phone") @NotBlank(message = "请输入手机号") String phone,
//            @RequestParam("idCard") @NotBlank(message = "请输入身份证号") String idCard) {
//
//
//        if (!RegUtils.checkIdCard(idCard))
//            return ResponseInfo.fail("非法身份证号码");
//        if (!RegUtils.checkPhone(phone))
//            return ResponseInfo.fail("非法手机号码");
//
//        if (password.compareTo(repeatPassword) != 0)
//            return ResponseInfo.fail("密码不一致");
//
//        QueryWrapper queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("username", phone);
//        UserInfoEntity userInfoEntity = userInfoService.getOne(queryWrapper);
//        if (userInfoEntity == null)
//            return ResponseInfo.fail("用户不存在");
//
//        if (userInfoEntity.getIdCard().compareTo(idCard) != 0)
//            return ResponseInfo.fail("身份证号不一致");
//        if (userInfoEntity.getName().compareTo(name) != 0)
//            return ResponseInfo.fail("姓名不一致");
//
//        UserInfoEntity user = new UserInfoEntity();
//        user.setId(userInfoEntity.getId());
//
//        user.setPassword(password);
//
//
////        //redis 数据更新
//        UserInfoEntity redisuserInfo = redisUserinfo.getUserInfoEntity1(phone);
//        if (redisuserInfo != null) {
//            redisuserInfo.setPassword(password);
//            redisUserinfo.setUserInfoEntity(redisuserInfo);
//        }
//        return ResponseInfo.success(userInfoService.updateById(user));
//    }

    //
//    @GetMapping("/forceResetLoginPwd")
//    @ApiOperation("强制重置登录密码为123456")
//    @ApiImplicitParams({
//            @ApiImplicitParam(value = "手机号码", name = "phone", dataType = "Stirng", paramType = "query", required = true),})
//    @Validated
//    public ResponseInfo forceLoginPwdReset(
//            @RequestParam("phone") @NotBlank(message = "请输入手机号码") String phone) {
//
//
//
//        QueryWrapper queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("username", phone);
//        UserInfoEntity userInfoEntity = userInfoService.getOne(queryWrapper);
//        if (userInfoEntity == null)
//            return ResponseInfo.fail("用户不存在");
//
//
//
//        UserInfoEntity user = new UserInfoEntity();
//        user.setId(userInfoEntity.getId());
//        String passwordencode = "123456";
//        user.setPassword(passwordencode);
//        userInfoService.updateById(user);
////        //redis 数据更新
//        UserInfoEntity redisuserInfo = redisUserinfo.getUserInfoEntity1(phone);
//        if (redisuserInfo != null) {
//            redisuserInfo.setPassword(passwordencode);
//            redisUserinfo.setUserInfoEntity(redisuserInfo);
//        }
//        return ResponseInfo.success(userInfoService.updateById(user));
//
//    }
//
//
//    @GetMapping("/forceResetLoginPwd")
//    @ApiOperation("修改密码")
//    @ApiImplicitParams({
//            @ApiImplicitParam(value = "重复新密码", name = "repeatloginNewPwd", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "登录新密码", name = "loginNewPwd", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "用户名", name = "account", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "秘钥", name = "key", dataType = "Stirng", paramType = "query", required = true),
//            @ApiImplicitParam(value = "识别码", name = "identify", dataType = "Stirng", paramType = "query", required = true) })
//    @Validated
//    public ResponseInfo forceResetLoginPwd(HttpServletRequest request,
//                                           @RequestParam("loginNewPwd") @NotBlank(message = "请输入密码") String loginNewPwd,
//                                           @RequestParam("repeatloginNewPwd") @NotBlank(message = "请输入重复密码") String repeatloginNewPwd,
//                                           @RequestParam("account") @NotBlank(message = "请输入用户名") String account,
//                                           @RequestParam("key") @NotBlank(message = "请输入秘钥") String key,
//                                           @RequestParam("identify") @NotBlank(message = "请输入6位标识") String identify) {
//
//
//
//        if (loginNewPwd.compareTo(repeatloginNewPwd) != 0)
//            return ResponseInfo.fail("新的登录密码不一致");
//
//        if (key.compareTo("123456") != 0)
//            return ResponseInfo.fail("秘钥错误");
//        if (identify.compareTo("123456") != 0)
//            return ResponseInfo.fail("6位标识错误");
//        UserInfoEntity redisuserInfo = redisUserinfo.getUserInfoEntity1(account);
//        if(redisuserInfo == null)
//            return ResponseInfo.fail("用户不存在");
//
//
//
//        if (redisuserInfo != null) {
//            redisuserInfo.setPassword(loginNewPwd);
//            redisUserinfo.setUserInfoEntity(redisuserInfo);
//        }
//
//        UserInfoEntity user = new UserInfoEntity();
//        user.setId(redisuserInfo.getId());
//        user.setPassword(loginNewPwd);
//        return ResponseInfo.success(userInfoService.saveOrUpdate(user));
//
//    }

}
