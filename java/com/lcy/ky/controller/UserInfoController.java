package com.lcy.ky.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.entity.*;
import com.lcy.ky.entity.http.FundDetailsEntity;
import com.lcy.ky.entity.http.TeamIncomeInfo;

import com.lcy.ky.pay.QieziPayParEntity;
import com.lcy.ky.pay.QieziPayResEntity;
import com.lcy.ky.rabbitmq.RabbitmqListen;
import com.lcy.ky.rabbitmq.UserCostMsg;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.*;
import com.lcy.ky.pay.QieziPay;
import com.lcy.ky.valid.ValidtorGroup;
import io.swagger.annotations.*;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.lcy.ky.rabbitmq.RabbitmqListen.Rabbit_Delay_Exchange_Name;
import static com.lcy.ky.rabbitmq.RabbitmqListen.Rabbit_QieziChecktRouteKey;
import static com.lcy.ky.rabbitmq.UserCostMsg.*;
import static io.lettuce.core.pubsub.PubSubOutput.Type.message;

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

    @Autowired
    UserPromotionIncomeService userPromotionIncomeService;

    @Autowired
    UserBankCardService userBankCardService;


    @Autowired
    MyRedissonLock myRedissonLock;


    @Autowired
    QieziPay qieziPay;

    @PostMapping("/info")
    @ApiOperation("基础信息")
    public ResponseInfo<UserInfoEntity> info(HttpServletRequest request) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", loginusr.getId());

        UserInfoEntity user = userInfoService.getOne(queryWrapper);


        String code = String.format("%04d", user.getId());
        user.setInvitationCode(code);

        return ResponseInfo.success(user);
    }

    @PostMapping("/team")
    @ApiOperation("团队信息")
    public ResponseInfo<TeamIncomeInfo> team(HttpServletRequest request) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        return ResponseInfo.success(userPromotionIncomeService.team(loginusr.getId()));
    }


    @PostMapping("/bankCardList")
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


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", loginusr.getId());
        UserInfoEntity userInfo = userInfoService.getOne(queryWrapper);

        if (userInfo == null)
            return ResponseInfo.fail("用户不存在");

        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

//        if (!bCryptPasswordEncoder.matches(userBankCardEntity.getPayPassword(), userInfo.getPayPassword())) {
//            return ResponseInfo.fail("支付密码错误");
//        }

        queryWrapper = new QueryWrapper();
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
        queryWrapper.eq("user_id",loginusr.getId());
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

    @PostMapping("/withdrawal")
    @ApiOperation("提现")
    public ResponseInfo withdrawal(HttpServletRequest request,
                                   @RequestBody @Validated(ValidtorGroup.insert.class) UserWithdrawalEntity userWithdrawalEntity) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        double balance = myRedissonLock.getUserCash(loginusr.getId()).doubleValue();

        if (balance < userWithdrawalEntity.getMoney().doubleValue())
            return ResponseInfo.fail("余额不足");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("number", userWithdrawalEntity.getBankCard());
        UserBankCardEntity uc = userBankCardService.getOne(queryWrapper);
        if (uc == null)
            return ResponseInfo.fail("银行卡不存在");

        //接口支付单位是元
        BigDecimal m = userWithdrawalEntity.getMoney();
        m.setScale(2, RoundingMode.HALF_UP);
        qieziPay.replacePay(String.valueOf(loginusr.getId()), loginusr.getName(),
                userWithdrawalEntity.getBankCard(),
                userWithdrawalEntity.getBankType(),
                loginusr.getPhone(),
                m);


        return ResponseInfo.success("发起提现成功!");
    }

    @GetMapping("/recharge")
    @ApiOperation("充值")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "money", name = "money", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "支付参数,微信(wx) 支付宝(zfb) 银行卡(yhk)", name = "wayCode", dataType = "String", paramType = "query", required = true)
    })
    public ResponseInfo<QieziPayResEntity> recharge(HttpServletRequest request, @RequestParam("money") Integer money,
                                                    @RequestParam("wayCode") String wayCode) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);


        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");
        //接口编码:微信(wx) 支付宝(zfb) 银行卡(yhk)


        //充值接口单位是分，入参 money是元
        ResponseInfo res = qieziPay.pay(loginusr.getId(), loginusr.getName(), loginusr.getPhone(), money, wayCode,0,0,"");


        return res;
    }

    @Autowired
    UserQieziPayService userQieziPayService;

    @PostMapping("/withdrawalRecord")
    @ApiOperation("提现记录")
    public ResponseInfo<List<UserQieziPayEntity>> withdrawalRecord(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("phone", loginusr.getPhone());
        queryWrapper.eq("transaction_type", 2);


        return ResponseInfo.success(userQieziPayService.list(queryWrapper));
    }


    @PostMapping("/fundDetails")
    @ApiOperation("资金明细")
    public ResponseInfo<List<FundDetailsEntity>> fundDetails(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("phone", loginusr.getPhone());
        queryWrapper.ne("transaction_type", 1);

        List<UserQieziPayEntity> qieziPayEntities = userQieziPayService.list(queryWrapper);


        QueryWrapper queryWrapper1 = new QueryWrapper();
        queryWrapper1.eq("cost_user_id", loginusr.getId());
        queryWrapper1.eq("income_user_id", loginusr.getId());
        List<UserPromotionIncomeEntity> promotionIncomeEntities = userPromotionIncomeService.list(queryWrapper1);


        List<FundDetailsEntity> fundDetailsEntities = new ArrayList<>();

        qieziPayEntities.stream().forEach(item -> {
            FundDetailsEntity f = new FundDetailsEntity();
            f.setTime(item.getCreateTime());
            f.setMoney(item.getMoney());

            f.setType("在线充值");
            f.setName("在线充值");
            fundDetailsEntities.add(f);
        });

        promotionIncomeEntities.stream().forEach(item -> {
            FundDetailsEntity f = new FundDetailsEntity();
            f.setTime(item.getCreateTime());
            f.setMoney(item.getCost());
            if (item.getCostType() == Cost_Type_Share) {
                f.setType("股权认购");
            } else if (item.getCostType() == Cost_Type_Jbj) {
                f.setType("健享财富产品");
            } else {
                f.setType("健享财富产品");
            }
            f.setName(item.getCostName());
            fundDetailsEntities.add(f);
        });

        List<FundDetailsEntity> res = fundDetailsEntities.stream().sorted(
                Comparator.comparing(FundDetailsEntity::getTime).reversed()).collect(Collectors.toList());

        return ResponseInfo.success(res);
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
                                 @Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "新的密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
                                 @RequestParam("loginNewPwd") @NotBlank(message = "请输入重复密码") String loginNewPwd,
                                 @RequestParam("repeatloginNewPwd") @NotBlank(message = "请输入姓名") String repeatloginNewPwd,
                                 @RequestParam("payPwd") String payPwd,
                                 @Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "新的支付密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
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


        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", loginusr.getId());
        UserInfoEntity userInfoEntity = userInfoService.getOne(queryWrapper);
        if (userInfoEntity == null)
            return ResponseInfo.fail("用户不存在");

        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();


        if (!bCryptPasswordEncoder.matches(loginPwd, userInfoEntity.getPassword()))
            return ResponseInfo.fail("登录密码验证失败");

        String loginNewPwdEncode = bCryptPasswordEncoder.encode(loginNewPwd);
        UserInfoEntity user = new UserInfoEntity();
        user.setId(userInfoEntity.getId());
        user.setPassword(loginNewPwdEncode);


        if (userInfoEntity.getPayPassword() != null) {

            if (payPwd == null || payPwd.isEmpty())
                return ResponseInfo.fail("支付密码不能为空");

            if (!bCryptPasswordEncoder.matches(payPwd, userInfoEntity.getPayPassword()))
                return ResponseInfo.fail("支付密码验证失败");
        }


        if (payNewPwd != null && !payNewPwd.isEmpty()) {

            String payNewPwdEncode = bCryptPasswordEncoder.encode(payNewPwd);
            user.setPayPassword(payNewPwdEncode);

        }

        redisUserinfo.deleteUserinfo(loginusr.getUsername());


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
        UserInfoEntity userInfoEntity = userInfoService.getOne(queryWrapper);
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

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", 1);
        GlobalParameterEntity globalParameter = globalParameterService.getOne(queryWrapper);


        return ResponseInfo.success(globalParameter.getDownloadUrl());

    }


//    @Autowired
//    RabbitTemplate rabbitTemplate;

//    @PostMapping("/test")
//    @ApiOperation("测试")
//    public String test(HttpServletRequest request) {
//
//        //rabbit  代付结果检测
////        MessagePostProcessor processor = new MessagePostProcessor() {
////            @Override
////            public Message postProcessMessage(Message message) throws AmqpException {
////                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
////                message.getMessageProperties().setHeader("x-delay", 1000L);//6分钟
////                return message;
////            }
////        };
//        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
////        rabbitTemplate.convertAndSend(Rabbit_Delay_Exchange_Name, Rabbit_QieziChecktRouteKey,
////                "3",processor);
//
//        rabbitTemplate.convertAndSend(Rabbit_Delay_Exchange_Name, Rabbit_QieziChecktRouteKey, message, msg -> {
//            //setDelay()的本质是对消息头设置 x-delay 参数，用来指定消息的延迟时间
//            msg.getMessageProperties().setDelay(1000);
//            return msg;
//        });
//        return  "SUCC";
//    }
}
