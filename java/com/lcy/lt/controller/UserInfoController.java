package com.lcy.lt.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.*;
import com.lcy.lt.entity.http.ProductStatistics;

import com.lcy.lt.entity.http.TeamIncomeInfo;
import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.redis.redisson.MyRedissonLock;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.*;
import com.lcy.lt.pay.QieziPay;
import com.lcy.lt.valid.ValidtorGroup;
import com.lcy.lt.entity.*;
import com.lcy.lt.service.*;
import io.swagger.annotations.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static com.lcy.lt.entity.IncomeConstant.FUND_GET_SEEK;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@RestController
@RequestMapping("/user")
@Api(tags = "我的")
@Validated
public class UserInfoController {


    @Autowired
    RedisUserinfo redisUserinfo;

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    GlobalParameterService globalParameterService;

//    @Autowired
//    UserPromotionIncomeService userPromotionIncomeService;

    @Autowired
    UserBankCardService userBankCardService;


    @Autowired
    FudaiService fudaiService;

    @Autowired
    FundService fundService;

    @Autowired
    LicaiService licaiService;

    @Autowired
    TransactionRecordsService transactionRecordsService;

    @Autowired
    ShareholdingService shareholdingService;
    @Autowired
    MyRedissonLock myRedissonLock;

    @Autowired
    ShareIncomeService shareIncomeService;
    @Autowired
    LicaiIncomeService licaiIncomeService;
    @Autowired
    FudaiIncomeService fudaiIncomeService;

    @Autowired
    FundIncomeService fundIncomeService;
    @Autowired
    SignInService signInService;
    @Autowired
    QieziPay qieziPay;

    @PostMapping("/info")
    @ApiOperation("基础信息")
    public ResponseInfo<UserInfoEntity> info(HttpServletRequest request) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        UserInfoEntity user = userInfoService.getById(loginusr.getId());


        String code = String.format("%05d", 95823 + user.getId());
        user.setInvitationCode(code);

        return ResponseInfo.success(user);
    }

    @GetMapping("/team")
    @ApiOperation("团队信息")
    public ResponseInfo<TeamIncomeInfo> team(HttpServletRequest request) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        return ResponseInfo.success(userInfoService.team(loginusr.getId()));
    }

//    @PostMapping("/designatedPersonnelTeam")
//    @ApiOperation("指定用户id的团队信息")
//    @ApiImplicitParams({
//            @ApiImplicitParam(value = "用户表中的id字段", name = "userId", dataType = "Integer", paramType = "query", required = true)})
//    public ResponseInfo<TeamIncomeInfo> team(HttpServletRequest request, @RequestParam Integer userId) {
//        return ResponseInfo.success(userPromotionIncomeService.team(userId));
//    }


    @GetMapping("/bankCardList")
    @ApiOperation("银行卡列表")
    public ResponseInfo<List<UserBankCardEntity>> bankCardList(HttpServletRequest request) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        return ResponseInfo.success(userBankCardService.list(queryWrapper));

    }


    @PostMapping("/addBankCard")
    @ApiOperation("添加银行卡")
    public ResponseInfo addBankCard(HttpServletRequest request, @RequestBody @Validated(ValidtorGroup.insert.class) UserBankCardEntity userBankCardEntity) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        UserInfoEntity userInfo = userInfoService.getById(loginusr.getId());

        if (userInfo == null)
            return ResponseInfo.fail("用户不存在");


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("number", userBankCardEntity.getNumber());
        UserBankCardEntity uc = userBankCardService.getOne(queryWrapper);
        if (uc != null)
            return ResponseInfo.fail("卡号已经存在");

        userBankCardEntity.setUserId(loginusr.getId());
        userBankCardService.save(userBankCardEntity);

        return ResponseInfo.success();
    }


    @PostMapping("/salaryRe")
    @ApiOperation("团长薪资申请")
    public ResponseInfo salaryRe(HttpServletRequest request, @RequestBody SalaryApplicationEntity sa) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        UserInfoEntity u = userInfoService.getById(loginusr.getId());
        if (u.getTeamSalary() != null && u.getTeamSalary() > 0)
            return ResponseInfo.fail("已申请过");

        if (u.getInvatetionActiveCount() == null || u.getInvatetionActiveCount() <= 50) {
            return ResponseInfo.fail("不符合条件");
        }

        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", loginusr.getId());
        updateWrapper.set("team_salary_request_status", 1);

        userInfoService.update(null, updateWrapper);
        return ResponseInfo.success("申请成功");
    }

    @GetMapping("/salaryReApply")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "id", name = "id", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "st", name = "是否通过，0不通过，2通过", dataType = "Integer", paramType = "query", required = true)
    })
    @ApiOperation("团长薪资申请审批")
    public ResponseInfo salaryReApply(HttpServletRequest request,
                                      @RequestParam("id") @NotNull(message = "id不能为空") Integer id,
                                      @RequestParam("st") @NotNull(message = "st不能为空") Integer st) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        UserInfoEntity u = userInfoService.getById(loginusr.getId());


        if (u.getInvatetionActiveCount() == null || u.getInvatetionActiveCount() <= 50) {
            return ResponseInfo.fail("不符合条件");
        }

        if (u.getTeamSalary() != null && u.getTeamSalary() > 0)
            return ResponseInfo.fail("已申请过");

        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.set("team_salary_request_status", st);
        updateWrapper.set("team_salary", 30000);

        userInfoService.update(null, updateWrapper);
        return ResponseInfo.success("审批成功");
    }
    @GetMapping("/salaryReList")
    @ApiOperation("团长薪资申请列表")
    public ResponseInfo salaryReApplyList(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper<UserInfoEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("team_salary_request_status", 1);

        return ResponseInfo.success(userInfoService.list( queryWrapper));
    }

    @GetMapping("/bindBankCard")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "id", name = "id", dataType = "Integer", paramType = "query", required = true)
    })
    @ApiOperation("绑定银行卡")
    public ResponseInfo bindBankCard(HttpServletRequest request, @RequestParam("id") @NotNull(message = "id不能为空") Integer id) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", id);
        queryWrapper.eq("user_id", loginusr.getId());
        UserBankCardEntity bankCardEntity = userBankCardService.getOne(queryWrapper);

        if (bankCardEntity == null)
            return ResponseInfo.fail("卡不存在");


        UserInfoEntity userInfoEntity = new UserInfoEntity();
        userInfoEntity.setId(loginusr.getId());
        userInfoEntity.setBankCardNumber(bankCardEntity.getNumber());
        userInfoEntity.setBankAddr(bankCardEntity.getAddr());
        userInfoEntity.setBankName(bankCardEntity.getType());

        userInfoService.saveOrUpdate(userInfoEntity);
        return ResponseInfo.success();
    }


    @GetMapping("/deleteBankCard")
    @ApiOperation("删除银行卡")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "id", name = "id", dataType = "Integer", paramType = "query", required = true)
    })
    public ResponseInfo deleteBankCard(HttpServletRequest request,
                                       @RequestParam("id")
                                       @NotNull(message = "id不能为空") Integer id) {
        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        userBankCardService.removeById(id);

        return ResponseInfo.success();
    }
    @GetMapping("/getInvestment")
    @ApiOperation("取出定投本金")
    public ResponseInfo getInvestment(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");
        FundEntity fundEntity = fundService.getById(1);
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("transaction_name", fundEntity.getInvestmentName());
        queryWrapper.eq("transaction_status",2);

        List<TransactionRecordsEntity> trList = transactionRecordsService.list(queryWrapper);
        if(trList == null || trList.size() == 0)
            return ResponseInfo.fail("未定投基金");

        TransactionRecordsEntity tr = trList.get(0);
        LocalDate t = tr.getCreateTime().toLocalDate();
        LocalDate t30 = t.plusDays(30);

        LocalDate curdata = LocalDate.now();

        if(curdata.isBefore(t30)){
            return ResponseInfo.fail("时间未到");
        }

        int seekmoney = 0;
        for (int i=0;i<trList.size();i++){
            seekmoney += (trList.get(i).getTransactionMoney().intValue());
        }
        userInfoService.updateUserIncome(FUND_GET_SEEK,loginusr.getId(),seekmoney);
        return ResponseInfo.success();
    }
    @PostMapping("/fundDetails")
    @ApiOperation("基金明细")
    public ResponseInfo<List<FundIncomeEntity>> fundDetails(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        return ResponseInfo.success(fundIncomeService.list(queryWrapper));
    }

    @PostMapping("/fudaiDetails")
    @ApiOperation("福袋明细")
    public ResponseInfo<List<FudaiIncomeEntity>> fudaiDetails(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        return ResponseInfo.success(fudaiIncomeService.list(queryWrapper));
    }

    @PostMapping("/licaiDetails")
    @ApiOperation("理财明细")
    public ResponseInfo<List<LicaiIncomeEntity>> licaiDetails(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        return ResponseInfo.success(licaiIncomeService.list(queryWrapper));
    }

    //
    @GetMapping("/shareDetails")
    @ApiOperation("原始股明细")
    public ResponseInfo<List<ShareIncomeEntity>> shareDetails(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        return ResponseInfo.success(shareIncomeService.list(queryWrapper));
    }


    @GetMapping("/resetpwd")
    @ApiOperation("重置密码")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "登录密码", name = "loginPwd", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "登录新密码", name = "loginNewPwd", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "登录重复新密码", name = "repeatloginNewPwd", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "支付密码", name = "payPwd", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "支付新密码", name = "payNewPwd", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "支付重复新密码", name = "payRepeateNewPwd", dataType = "Stirng", paramType = "query", required = true)
    })
    @Validated
    public ResponseInfo resetpwd(HttpServletRequest request,
                                 @RequestParam("loginPwd") @NotBlank(message = "请输入密码") String loginPwd,
                                 //@Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "新的密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
                                 @RequestParam("loginNewPwd") @NotBlank(message = "请输入重复密码") String loginNewPwd,
                                 @RequestParam("repeatloginNewPwd") @NotBlank(message = "请输入姓名") String repeatloginNewPwd,
                                 @RequestParam("payPwd") String payPwd,
                                 //@Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "新的支付密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
                                 @RequestParam("payNewPwd") String payNewPwd,
                                 @RequestParam("payRepeateNewPwd") @NotBlank(message = "请输入重复支付密码") String payRepeateNewPwd) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        if (loginNewPwd.compareTo(repeatloginNewPwd) != 0)
            return ResponseInfo.fail("新的登录密码不一致");

        if (payNewPwd.compareTo(payRepeateNewPwd) != 0)
            return ResponseInfo.fail("新的支付密码不一致");

        UserInfoEntity userInfoEntity = userInfoService.getById(loginusr.getId());
        UserInfoEntity redisuserInfo = redisUserinfo.getUserInfoEntity1(loginusr.getUsername());

        if (userInfoEntity == null)
            return ResponseInfo.fail("用户不存在");


        if (loginPwd.compareTo(userInfoEntity.getPassword()) != 0)
            return ResponseInfo.fail("登录密码验证失败");

        String loginNewPwdEncode = loginNewPwd;
        UserInfoEntity user = new UserInfoEntity();
        user.setId(userInfoEntity.getId());
        user.setPassword(loginNewPwdEncode);

        if (redisuserInfo != null)
            redisuserInfo.setPassword(loginNewPwdEncode);

        if (userInfoEntity.getPayPassword() != null) {

            if (payPwd == null || payPwd.isEmpty())
                return ResponseInfo.fail("支付密码不能为空");

            if (payPwd.compareTo(userInfoEntity.getPayPassword()) != 0)
                return ResponseInfo.fail("支付密码验证失败");
        }


        if (payNewPwd != null && !payNewPwd.isEmpty()) {

            String payNewPwdEncode = payNewPwd;
            user.setPayPassword(payNewPwdEncode);

            if (redisuserInfo != null)
                redisuserInfo.setPayPassword(payNewPwdEncode);
        }
        if (redisuserInfo != null)
            redisUserinfo.setUserInfoEntity(redisuserInfo);


        return ResponseInfo.success(userInfoService.saveOrUpdate(user));

    }


    @GetMapping("/setInfo")
    @ApiOperation("实名信息")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "身份证", name = "idCard", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "姓名", name = "name", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "手机号", name = "phone", dataType = "Stirng", paramType = "query", required = true),
            @ApiImplicitParam(value = "收货地址", name = "addr", dataType = "Stirng", paramType = "query", required = true)
    })
    @Validated
    public ResponseInfo setInfo(HttpServletRequest request,
                                @RequestParam("idCard") @NotBlank(message = "请输入身份证号码") String idCard,
                                @RequestParam("name") @NotBlank(message = "请输入姓名") String name,
                                @RequestParam("phone") @NotBlank(message = "请输入手机号") String phone,
                                @RequestParam("addr") @NotBlank(message = "请输入收货地址") String addr) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", loginusr.getId());
        UserInfoEntity userInfoEntity = userInfoService.getById(loginusr.getId());
        if (userInfoEntity == null)
            return ResponseInfo.fail("用户不存在");


        UserInfoEntity user = new UserInfoEntity();
        user.setId(userInfoEntity.getId());
        user.setPhone(phone);
        user.setName(name);
        user.setIdCard(idCard);
        user.setAddr(addr);

        return ResponseInfo.success(userInfoService.saveOrUpdate(user));
    }

    @PostMapping("/downloadUrl")
    @ApiOperation("下载url")
    public ResponseInfo downloadUrl(HttpServletRequest request) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        GlobalParameterEntity globalParameter = globalParameterService.getById(1);


        return ResponseInfo.success(globalParameter.getDownloadUrl());

    }

    @GetMapping("/productStatistics")
    @ApiOperation("持有产品")
    public ResponseInfo<List<ProductStatistics>> productStatistics(HttpServletRequest request) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        FudaiEntity fudaiEntity = fudaiService.getById(1);
        ShareholdingEntity shareholdingEntity = shareholdingService.getById(1);
        LicaiEntity licaiEntity = licaiService.getById(1);
        FundEntity fundEntity = fundService.getById(1);

        UserInfoEntity userInfoEntity = userInfoService.getById(loginusr.getId());


        List<ProductStatistics> allStatistics = new ArrayList<>();


        allStatistics.add(new ProductStatistics(fudaiEntity.getName(),
                String.valueOf(userInfoEntity.getFudaiCount()),
                String.valueOf(userInfoEntity.getFudaiIncomeDaily()),
                String.valueOf(userInfoEntity.getFudaiIncome())));

        allStatistics.add(new ProductStatistics(licaiEntity.getName(),
                String.valueOf(userInfoEntity.getLichaiCount()),
                String.valueOf(userInfoEntity.getLichaiIncomeDaily()),
                String.valueOf(userInfoEntity.getLichaiIncome())));

        allStatistics.add(new ProductStatistics(shareholdingEntity.getName(),
                String.valueOf(userInfoEntity.getShareCount()),
                String.valueOf(userInfoEntity.getShareIncomeDaily()),
                String.valueOf(userInfoEntity.getShareIncome())));


//        allStatistics.add(new ProductStatistics(fundEntity.getName(),
//                String.valueOf(userInfoEntity.getFundInvestmentCount()+userInfoEntity.getFundReinvestmentCount()),
//                String.valueOf(userInfoEntity.getFundInvestmentIncomeDaily() + userInfoEntity.getFundReinvestmentIncomeDaily()),
//                String.valueOf(userInfoEntity.getFundInvestmentIncome()+userInfoEntity.getFundReinvestmentIncome())));

        return ResponseInfo.success(allStatistics);

    }


    @GetMapping("/getTicket")
    @ApiOperation("获取门票")
    @Validated
    public ResponseInfo setInfo(HttpServletRequest request) {


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper<TransactionRecordsEntity> queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("transaction_status", 2);
        List<TransactionRecordsEntity> trlist = transactionRecordsService.list(queryWrapper);

        if (trlist.size() > 0) {
            String code = String.format("%05d", loginusr.getId());
            return ResponseInfo.success(new TString("YSMLTSS2024" + code));
        }

        return ResponseInfo.fail("条件不符");
    }



}
