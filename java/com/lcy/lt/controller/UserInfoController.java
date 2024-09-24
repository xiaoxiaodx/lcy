package com.lcy.lt.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.lt.entity.*;
import com.lcy.lt.entity.http.ProductStatistics;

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
import java.util.*;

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


        String code = String.format("%05d", user.getId());
        user.setInvitationCode(code);

        return ResponseInfo.success(user);
    }

//    @PostMapping("/team")
//    @ApiOperation("团队信息")
//    public ResponseInfo<TeamIncomeInfo> team(HttpServletRequest request) {
//
//        String token = request.getHeader("token");
//
//        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
//
//        if (loginusr == null)
//            return ResponseInfo.fail("用户不存在");
//
//        return ResponseInfo.success(userPromotionIncomeService.team(loginusr.getId()));
//    }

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

//    @PostMapping("/withdrawallocak")
//    @ApiOperation("提现锁测试")
//    public ResponseInfo withdrawal(){
//        if (redisUserinfo.getWithdrawalLock("11111")) {
//            return ResponseInfo.fail("24小时内只能提现一次!");
//        }
//        return ResponseInfo.success();
//    }
//
//    @PostMapping("/withdrawal")
//    @ApiOperation("提现")
//    public ResponseInfo withdrawal(HttpServletRequest request,
//                                   @RequestBody @Validated(ValidtorGroup.insert.class) UserWithdrawalEntity userWithdrawalEntity) {
//
//        //http://timor.tech/api/holiday/year
//
//        DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");
//
//        if (DateTimeUtil.isHoliday(LocalDate.now().format(DAY_FORMATTER))) {
//            return ResponseInfo.fail("节假日禁止提现!");
//        }
//
//        if (!DateTimeUtil.isWithinRange(LocalTime.of(10, 0), LocalTime.of(16, 0))) {
//            return ResponseInfo.fail("非工作时间禁止提现!");
//        }
//
//
//        String token = request.getHeader("token");
//        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
//        if (loginusr == null)
//            return ResponseInfo.fail("用户不存在");
//
//        if (redisUserinfo.getWithdrawalLock(token)) {
//            return ResponseInfo.fail("24小时内只能提现一次!");
//        }
//
//        QueryWrapper queryWrapper1 = new QueryWrapper();
//        queryWrapper1.eq("id", loginusr.getId());
//        UserInfoEntity userInfoEntity = userInfoService.getOne(queryWrapper1);
//        if (userInfoEntity.getBlackStatus() != null && userInfoEntity.getBlackStatus() == 1) {
//            return ResponseInfo.fail("禁止提现,请联系管理员!");
//        }
//
//        if (userInfoEntity.getBankCardNumber() == null || userInfoEntity.getBankCardNumber().isEmpty())
//            return ResponseInfo.fail("银行卡不存在,请先绑卡");
//
//        int balance = userInfoEntity.getWithdrawalBalance();
//        int withdrawal = userWithdrawalEntity.getMoney();
//        if (balance < withdrawal)
//            return ResponseInfo.fail("余额不足");
//
//        //接口支付单位是元
//        int m = withdrawal + 2;//每笔提现都需要加2元
//        boolean issucc = qieziPay.replacePay(String.valueOf(loginusr.getId()), loginusr.getName(),
//                userInfoEntity.getBankCardNumber(),
//                userInfoEntity.getBankName(),
//                loginusr.getPhone(),
//                m);
//        if (issucc) {
//            userInfoService.updateWithdrawalBalance(loginusr.getId(),-withdrawal);
//            return ResponseInfo.success("发起提现成功!");
//        } else {
//            return ResponseInfo.success("发起提现失败!");
//        }
//    }

//    @GetMapping("/recharge")
//    @ApiOperation("充值")
//    @ApiImplicitParams({
//            @ApiImplicitParam(value = "money", name = "money", dataType = "Integer", paramType = "query", required = true),
//            @ApiImplicitParam(value = "支付参数,微信(wx) 支付宝(zfb) 银行卡(yhk)", name = "wayCode", dataType = "String", paramType = "query", required = true)
//    })
//    public ResponseInfo<QieziPayResEntity> recharge(HttpServletRequest request, @RequestParam("money") Integer money,
//                                                    @RequestParam("wayCode") String wayCode) {
//
//        String token = request.getHeader("token");
//        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
//
//
//        if (loginusr == null)
//            return ResponseInfo.fail("用户不存在");
//        //接口编码:微信(wx) 支付宝(zfb) 银行卡(yhk)
//
//
//        //充值接口单位是分，入参 money是元
//        ResponseInfo res = qieziPay.pay(loginusr.getId(), loginusr.getName(), loginusr.getPhone(), money,
//                wayCode, UserQieziPayEntity.TransactionType_Recharge, 0, 0, 0, "");
//
//
//        return res;
//    }

//    @Autowired
//    UserQieziPayService userQieziPayService;

//    @PostMapping("/withdrawalRecord")
//    @ApiOperation("提现记录")
//    public ResponseInfo<List<UserQieziPayEntity>> withdrawalRecord(HttpServletRequest request) {
//
//        String token = request.getHeader("token");
//        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
//
//        if (loginusr == null)
//            return ResponseInfo.fail("用户不存在");
//
//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.eq("phone", loginusr.getPhone());
//        queryWrapper.eq("transaction_type", 2);
//
//
//        return ResponseInfo.success(userQieziPayService.list(queryWrapper));
//    }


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


        if (loginPwd.compareTo(userInfoEntity.getPassword())!=0)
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

            if (payPwd.compareTo(userInfoEntity.getPayPassword())!=0)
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
            @ApiImplicitParam(value = "手机号", name = "phone", dataType = "Stirng", paramType = "query", required = true)
    })
    @Validated
    public ResponseInfo setInfo(HttpServletRequest request,
                                @RequestParam("idCard") @NotBlank(message = "请输入身份证号码") String idCard,
                                @RequestParam("name") @NotBlank(message = "请输入姓名") String name,
                                @RequestParam("phone") @NotBlank(message = "请输入手机号") String phone) {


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
        user.setPhone1(phone);
        user.setName(name);
        user.setIdCard(idCard);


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
        return ResponseInfo.success(allStatistics);

    }


    //    @Autowired
//    UserQieziPayService qieziPayService;
    @Autowired
    RabbitTemplate rabbitTemplate;

//    @GetMapping("/forcePay")
//    @ApiOperation("强制支付成功")
//    @ApiImplicitParams({
//            @ApiImplicitParam(value = "本系统订单号", name = "outTradeNo", dataType = "String", paramType = "query", required = true)
//    })
//    public ResponseInfo forcePay(HttpServletRequest request,
//                                 @RequestParam("outTradeNo")
//                                 @NotBlank(message = "订单号不能为空") String outTradeNo) {
//
//        String token = request.getHeader("token");
//        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
//        if (loginusr == null)
//            return ResponseInfo.fail("用户不存在");
//
//        String[] strarr = outTradeNo.split("_");
//
//        String usrid = strarr[3];
//
//        MyLogger.forcePayLogger().info("------>>>>>>强制支付成功 :" + " outTradeNo:" + outTradeNo + " user_id:" + usrid);
//
//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.eq("appOrderNo", outTradeNo);
//        queryWrapper.eq("status", 3);
//        queryWrapper.eq("user_id", usrid);
//
//        UserQieziPayEntity qieziPayEntity = qieziPayService.getOne(queryWrapper);
//
//        if (qieziPayEntity == null) {
//            MyLogger.forcePayLogger().info("不是超时的订单:" + outTradeNo);
//            return ResponseInfo.fail("不是超时的订单:" + outTradeNo);
//        }
//
//        qieziPayEntity.setStatus((byte) 2);
//        qieziPayEntity.setRemark("强制支付成功");
//        qieziPayService.saveOrUpdate(qieziPayEntity);
//
//
//        MyLogger.forcePayLogger().info("强制支付成功:" + outTradeNo);
//        //所有状态都为支付成功
//        byte tstate =2 ;
//
//        int ppt = qieziPayEntity.getPurchaseProductType();
//
//        if (ppt == UserCostMsg.Cost_Type_Recharge) {
//
//            BigDecimal yuan = qieziPayEntity.getMoney();
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashIncomeRouteKey,
//                    new UserCashIncomeMsg(Cash_Income_Type_Recharge, yuan, qieziPayEntity.getUserId()));
//
//        } else if (ppt == UserCostMsg.Cost_Type_Product) {
//
//            UserProductEntity entity = new UserProductEntity();
//            entity.setProductId(qieziPayEntity.getPurchaseProductId());
//            entity.setUserId(qieziPayEntity.getUserId());
//            entity.setPurchaseStatus(tstate);
//            entity.setPrice(qieziPayEntity.getMoney());
//            entity.setPurchaseTime(TimeZoneUtil.now());
//            entity.setProductName(qieziPayEntity.getPurchaseProductName());
//            entity.setId(qieziPayEntity.getUserProductId());
//
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, entity);
//
//        } else if (ppt == UserCostMsg.Cost_Type_Share) {
//            UserShareEntity entity = new UserShareEntity();
//            entity.setShareId(qieziPayEntity.getPurchaseProductId());
//            entity.setUserId(qieziPayEntity.getUserId());
//            entity.setPurchaseStatus(tstate);
//            entity.setPrice(qieziPayEntity.getMoney());
//            entity.setPurchaseTime(TimeZoneUtil.now());
//            entity.setShareName(qieziPayEntity.getPurchaseProductName());
//            entity.setId(qieziPayEntity.getUserProductId());
//
//            //
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, entity);
//            //产生的ipo
//            QueryWrapper qw = new QueryWrapper();
//            qw.eq("id", qieziPayEntity.getPurchaseProductId());
//            ShareEntity share = shareService.getOne(qw);
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_IpoIncomeRouteKey, new UserIpoMsg(
//                    qieziPayEntity.getUserId(),
//                    share.getIpoCount(), share.getInitialShareCount()));
//
//        } else if (ppt == UserCostMsg.Cost_Type_Jbj) {
//            UserJbjEntity entity = new UserJbjEntity();
//            entity.setJbjId(qieziPayEntity.getPurchaseProductId());
//            entity.setUserId(qieziPayEntity.getUserId());
//            entity.setPurchaseStatus(tstate);
//            entity.setPrice(qieziPayEntity.getMoney());
//            entity.setPurchaseTime(TimeZoneUtil.now());
//            entity.setId(qieziPayEntity.getUserProductId());
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, entity);
//        } else if (ppt == UserCostMsg.Cost_Type_Card) {
//            UserCardEntity entity = new UserCardEntity();
//            entity.setId(qieziPayEntity.getUserProductId());
//            entity.setCardId(qieziPayEntity.getPurchaseProductId());
//            entity.setUserId(qieziPayEntity.getUserId());
//            entity.setPurchaseStatus(tstate);
//            entity.setPrice(qieziPayEntity.getMoney());
//            entity.setPurchaseTime(TimeZoneUtil.now());
//            entity.setCardName(qieziPayEntity.getPurchaseProductName());
//            rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
//            rabbitTemplate.convertAndSend(Rabbit_ExchangeName, Rabbit_CashSettlementRouteKey, entity);
//        }
//
//
//        return ResponseInfo.success();
//    }

}
