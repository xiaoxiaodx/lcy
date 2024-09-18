package com.lcy.ky.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.entity.*;
import com.lcy.ky.pay.QieziPay;
import com.lcy.ky.pay.QieziPayResEntity;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.*;
import com.lcy.ky.utils.AccessLimit;
import com.lcy.ky.utils.CalculationUtils;
import com.lcy.ky.utils.DateTimeUtil;
import com.lcy.ky.valid.ValidtorGroup;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * <p>
 * 团队推广 前端控制器
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@RestController
@RequestMapping("/transaction")
@Api(tags = "交易")
public class TransactionRecordsController {

    @Autowired
    RedisUserinfo redisUserinfo;

    @Autowired
    ShareholdingService shareholdingService;

    @Autowired
    FudaiService fudaiService;

    @Autowired
    LicaiService licaiService;
    @Autowired
    TransactionRecordsService transactionRecordsService;


    @Autowired
    UserInfoService userInfoService;

    @Autowired
    QieziPay qieziPay;


    @PostMapping("/purchaseShare")
    @ApiOperation("购买股份,前端控制访问速度")
    @AccessLimit(apiTokenCycle = 5)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "数量", name = "count", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "支付方式", name = "wayCode", dataType = "String", paramType = "query", required = true)
    })
    public ResponseInfo purchaseShare(HttpServletRequest request,
                                      @RequestParam("count") @Min(value = 1, message = "数量必须大于0")@Max(value = 10, message = "数量不能超过10") Integer count,
                                      @RequestParam("wayCode") @NotNull(message = "支付方式不能为空") String wayCode) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        ShareholdingEntity shareholdingEntity = shareholdingService.getById(1);


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("tranaction_name", shareholdingEntity.getName());
        queryWrapper.eq("tranaction_status", 1);
        TransactionRecordsEntity tr = transactionRecordsService.getOne(queryWrapper);
        if (tr != null)
            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");


        queryWrapper.eq("tranaction_status", 2);
        int puchasecount = transactionRecordsService.count(queryWrapper);
        int limite = shareholdingEntity.getPurchaseLimits();
        int enableCount = limite - puchasecount;
        if(count>enableCount)
            return ResponseInfo.fail("该产品限购"+limite+"份!");

        //生成交易记录
        tr = new TransactionRecordsEntity();
        tr.setUserId(loginusr.getId());
        tr.setUserName(loginusr.getName());
        tr.setTransactionName(shareholdingEntity.getName());
        tr.setTransactionMoney(BigDecimal.valueOf(shareholdingEntity.getSeedMoney()*count));
        tr.setProductCount(count);

        ResponseInfo<QieziPayResEntity> res = qieziPay.pay(tr, wayCode);
        return res;
    }


    @PostMapping("/purchaseFudai")
    @ApiOperation("购买福袋,前端控制访问速度")
    @AccessLimit(apiTokenCycle = 5)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "支付方式", name = "wayCode", dataType = "String", paramType = "query", required = true)
    })
    public ResponseInfo purchaseFudai(HttpServletRequest request,
                                      @RequestParam("wayCode") @NotNull(message = "支付方式不能为空") String wayCode) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        FudaiEntity fudaiEntity = fudaiService.getById(1);


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("tranaction_name", fudaiEntity.getName());
        queryWrapper.eq("tranaction_status", 1);
        TransactionRecordsEntity transactionRecordsEntity = transactionRecordsService.getOne(queryWrapper);

        if (transactionRecordsEntity != null)
            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");

        queryWrapper.eq("tranaction_status", 2);
        transactionRecordsEntity = transactionRecordsService.getOne(queryWrapper);
        if (transactionRecordsEntity != null)
            return ResponseInfo.fail("该产品限购一份!");

        transactionRecordsEntity = new TransactionRecordsEntity();
        transactionRecordsEntity.setUserId(loginusr.getId());
        transactionRecordsEntity.setUserName(loginusr.getName());
        transactionRecordsEntity.setTransactionName(fudaiEntity.getName());
        transactionRecordsEntity.setTransactionMoney(BigDecimal.valueOf(fudaiEntity.getSeedMoney()));

        return qieziPay.pay(transactionRecordsEntity, wayCode);
    }


    @PostMapping("/purchaseLicai")
    @ApiOperation("购买理财,前端控制访问速度")
    @AccessLimit(apiTokenCycle = 5)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "数量", name = "count", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "支付方式", name = "wayCode", dataType = "String", paramType = "query", required = true)
    })
    public ResponseInfo purchaseLicai(HttpServletRequest request,
                                      @RequestParam("count")  Integer count,
                                      @RequestParam("wayCode") @NotNull(message = "支付方式不能为空") String wayCode) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        LicaiEntity licaiEntity = licaiService.getById(1);

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("tranaction_name", licaiEntity.getName());
        queryWrapper.eq("tranaction_status", 1);
        TransactionRecordsEntity transactionRecordsEntity = transactionRecordsService.getOne(queryWrapper);

        if (transactionRecordsEntity != null)
            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");


        transactionRecordsEntity = new TransactionRecordsEntity();
        transactionRecordsEntity.setUserId(loginusr.getId());
        transactionRecordsEntity.setUserName(loginusr.getName());
        transactionRecordsEntity.setTransactionName(licaiEntity.getName());
        transactionRecordsEntity.setTransactionMoney(BigDecimal.valueOf(licaiEntity.getSeedMoney()));

        return qieziPay.pay(transactionRecordsEntity, wayCode);
    }



    @PostMapping("/withdrawal")
    @ApiOperation("提现")
    public ResponseInfo withdrawal(HttpServletRequest request,
                                   @RequestBody @Validated(ValidtorGroup.insert.class) UserWithdrawalEntity userWithdrawalEntity) {

        //http://timor.tech/api/holiday/year

        DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

        if (DateTimeUtil.isHoliday(LocalDate.now().format(DAY_FORMATTER))) {
            return ResponseInfo.fail("节假日禁止提现!");
        }

        if (!DateTimeUtil.isWithinRange(LocalTime.of(9, 0), LocalTime.of(17, 0))) {
            return ResponseInfo.fail("非工作时间禁止提现!");
        }


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        if (redisUserinfo.getWithdrawalLock(token)) {
            return ResponseInfo.fail("24小时内只能提现一次!");
        }

        UserInfoEntity userInfoEntity = userInfoService.getUserWithdrawalBalance(loginusr.getId());
        BigDecimal balance = userInfoEntity.getWithdrawalBalance();
        int withdrawal = userWithdrawalEntity.getMoney();
        if (balance.doubleValue() < withdrawal)
            return ResponseInfo.fail("余额不足");

        if (userInfoEntity.getBlackStatus() != null && userInfoEntity.getBlackStatus() == 1) {
            return ResponseInfo.fail("禁止提现,请联系管理员!");
        }

        if (userInfoEntity.getBankCardNumber() == null || userInfoEntity.getBankCardNumber().isEmpty())
            return ResponseInfo.fail("银行卡不存在,请先绑卡");

        // 提现金额 + 税费 + 手续费 才是满足要求的提现
        //接口支付单位是元
        double total = CalculationUtils.mul(String.valueOf(withdrawal), String.valueOf(1.06)) + 2;

        if(total < userWithdrawalEntity.getMoney()){
            return ResponseInfo.fail("余额不足,请查看所剩余额是否足够抵扣税费");
        }
        boolean issucc = qieziPay.replacePay(String.valueOf(loginusr.getId()), loginusr.getName(),
                userInfoEntity.getBankCardNumber(),
                userInfoEntity.getBankName(),
                loginusr.getPhone(),
                total);

        if (issucc) {
            userInfoService.updateUserWithdrawalBalance(loginusr.getId(),-withdrawal);
            return ResponseInfo.success("发起提现成功!");
        } else {
            return ResponseInfo.success("发起提现失败!");
        }
    }
}
