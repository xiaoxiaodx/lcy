package com.lcy.lt.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.lt.entity.*;
import com.lcy.lt.entity.*;
import com.lcy.lt.pay.QieziPay;
import com.lcy.lt.pay.QieziPayResEntity;
import com.lcy.lt.redis.RedisUserinfo;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.*;
import com.lcy.lt.service.*;
import com.lcy.lt.utils.AccessLimit;
import com.lcy.lt.utils.CalculationUtils;
import com.lcy.lt.utils.DateTimeUtil;
import com.lcy.lt.valid.ValidtorGroup;
import io.reactivex.rxjava3.core.Completable;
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
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.lcy.lt.config.DateTimeConfig.DEFAULT_DATETIME_FORMAT;
import static com.lcy.lt.entity.IncomeConstant.*;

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
    SignInService signInService;

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    LicaiIncomeService licaiIncomeService;
    @Autowired
    ShareIncomeService shareIncomeService;

    @Autowired
    FudaiIncomeService fudaiIncomeService;


    @Autowired
    QieziPay qieziPay;

    @Autowired
    FundService fundService;
    @Autowired
    FundIncomeService fundIncomeService;

    @GetMapping("/purchaseShare")
    @ApiOperation("购买股份,前端控制访问速度")
    @AccessLimit(apiTokenCycle = 5)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "数量", name = "count", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "支付方式", name = "wayCode", dataType = "String", paramType = "query", required = true)
    })
    public ResponseInfo purchaseShare(HttpServletRequest request,
                                      @RequestParam("count") @Min(value = 1, message = "数量必须大于0") @Max(value = 10, message = "数量不能超过10") Integer count,
                                      @RequestParam("wayCode") @NotNull(message = "支付方式不能为空") String wayCode) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        ShareholdingEntity shareholdingEntity = shareholdingService.getById(1);


//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.eq("user_id", loginusr.getId());
//        queryWrapper.eq("transaction_name", shareholdingEntity.getName());
//        queryWrapper.eq("transaction_status", 1);
//        TransactionRecordsEntity tr = transactionRecordsService.getOne(queryWrapper);
//        if (tr != null)
//            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");


//        queryWrapper.eq("transaction_status", 2);
//        int puchasecount = transactionRecordsService.count(queryWrapper);
//        int limite = shareholdingEntity.getPurchaseLimits();
//        int enableCount = limite - puchasecount;
//        if (count > enableCount)
//            return ResponseInfo.fail("该产品限购" + limite + "份!");

        //生成交易记录
        int paymoney = shareholdingEntity.getSeedMoney() * count;
        TransactionRecordsEntity tr = new TransactionRecordsEntity();
        tr.setUserId(loginusr.getId());
        tr.setUserName(loginusr.getName());
        tr.setTransactionName(shareholdingEntity.getName());
        tr.setTransactionMoney(BigDecimal.valueOf(paymoney));
        tr.setProductCount(count);
        tr.setProductUnitPrice(shareholdingEntity.getSeedMoney());

        ResponseInfo<QieziPayResEntity> res = qieziPay.pay(tr, wayCode);
        return res;
    }


    @GetMapping("/purchaseFund")
    @ApiOperation("定投基金,前端控制访问速度")
    @AccessLimit(apiTokenCycle = 5)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "支付方式", name = "wayCode", dataType = "String", paramType = "query", required = true),
            @ApiImplicitParam(value = "数量", name = "count", dataType = "Integer", paramType = "query", required = true)
    })
    public ResponseInfo purchaseFund(HttpServletRequest request,
                                     @RequestParam("wayCode") @NotNull(message = "支付方式不能为空") String wayCode,
                                     @RequestParam("count") @Min(value = 1, message = "数量必须大于0") @Max(value = 100, message = "数量不能超过100") Integer count) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        FundEntity fundEntity = fundService.getById(1);
        int paymoney = fundEntity.getInvestmentPrice() * count;

        if(wayCode.compareTo("ye")==0) {

            UserInfoEntity userInfoEntity = userInfoService.getById(loginusr.getId());
            BigDecimal fundbalance = userInfoEntity.getFundBalance();
            if (fundbalance.doubleValue() < paymoney) {
                return ResponseInfo.fail("基金余额不足");
            }

            TransactionRecordsEntity tr = new TransactionRecordsEntity();
            tr.setUserId(loginusr.getId());
            tr.setUserName(loginusr.getName());
            tr.setTransactionName(fundEntity.getInvestmentName());
            tr.setTransactionMoney(BigDecimal.valueOf(paymoney));
            tr.setProductCount(count);
            tr.setProductUnitPrice(fundEntity.getInvestmentPrice());
            tr.setTransactionStatus((byte) 2);
            tr.setRemarks("成功");
            transactionRecordsService.save(tr);

            userInfoService.updateUserFundInvestmentCount(loginusr.getId(), count);
            //复投影响 基金余额 加锁处理
            userInfoService.updateUserIncome(PRODUCT_Investment, loginusr.getId(), paymoney);
            return ResponseInfo.success();

        }else{
            TransactionRecordsEntity tr = new TransactionRecordsEntity();
            tr.setUserId(loginusr.getId());
            tr.setUserName(loginusr.getName());
            tr.setTransactionName(fundEntity.getInvestmentName());
            tr.setTransactionMoney(BigDecimal.valueOf(paymoney));
            tr.setProductCount(count);
            tr.setProductUnitPrice(fundEntity.getInvestmentPrice());
            return qieziPay.pay(tr, wayCode);
        }


    }


    @GetMapping("/purchaseReFund")
    @ApiOperation("复投基金,前端控制访问速度")
    @AccessLimit(apiTokenCycle = 5)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "支付方式", name = "wayCode", dataType = "String", paramType = "query", required = true),
            @ApiImplicitParam(value = "数量", name = "count", dataType = "Integer", paramType = "query", required = true)
    })
    public ResponseInfo purchaseReFund(HttpServletRequest request,
                                       @RequestParam("wayCode") @NotNull(message = "支付方式不能为空") String wayCode,
                                       @RequestParam("count") @Min(value = 1, message = "数量必须大于0") @Max(value = 100, message = "数量不能超过100") Integer count) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", loginusr.getId());
        queryWrapper.eq("transaction_name", "定投");
        queryWrapper.eq("transaction_status", 2);
        List<TransactionRecordsEntity> trlist = transactionRecordsService.list(queryWrapper);

        if(trlist ==null)
            return ResponseInfo.fail("需要定投5次才能复投");
        else{
            int tsize = 0;
            for (int i=0;i< trlist.size();i++){
                TransactionRecordsEntity t = trlist.get(i);
                if(t != null)
                    tsize += t.getProductCount().intValue();
            }
            if(tsize<5)
                return ResponseInfo.fail("需要定投5次才能复投");
        }

        FundEntity fundEntity = fundService.getById(1);
        int paymoney = fundEntity.getInvestmentPrice() * count;

        if(wayCode.compareTo("ye")==0) {

            UserInfoEntity userInfoEntity = userInfoService.getById(loginusr.getId());
            BigDecimal fundbalance = userInfoEntity.getFundBalance();
            if (fundbalance.doubleValue() < paymoney) {
                return ResponseInfo.fail("基金余额不足");
            }

            TransactionRecordsEntity tr = new TransactionRecordsEntity();
            tr.setUserId(loginusr.getId());
            tr.setUserName(loginusr.getName());
            tr.setTransactionName(fundEntity.getReinvestmentName());
            tr.setTransactionMoney(BigDecimal.valueOf(paymoney));
            tr.setProductCount(count);
            tr.setProductUnitPrice(fundEntity.getInvestmentPrice());
            tr.setTransactionStatus((byte) 2);
            tr.setRemarks("成功");
            transactionRecordsService.save(tr);

            userInfoService.updateUserFundReinvestmentCount(loginusr.getId(), count);
            //复投影响 基金余额 加锁处理
            userInfoService.updateUserIncome(PRODUCT_REINVESTEMT, loginusr.getId(), paymoney);
            return ResponseInfo.success();
        }else{

            TransactionRecordsEntity tr = new TransactionRecordsEntity();
            tr.setUserId(loginusr.getId());
            tr.setUserName(loginusr.getName());
            tr.setTransactionName(fundEntity.getReinvestmentName());
            tr.setTransactionMoney(BigDecimal.valueOf(paymoney));
            tr.setProductCount(count);
            tr.setProductUnitPrice(fundEntity.getInvestmentPrice());
            return qieziPay.pay(tr, wayCode);
        }

    }

    @GetMapping("/fundWithdrawal")
    @ApiOperation("基金余额与现金余额互转")
    @AccessLimit(apiTokenCycle = 5)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "类型(1:基金转现金 2：现金转基金)", name = "type", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "金额", name = "money", dataType = "Integer", paramType = "query", required = true)
    })
    public ResponseInfo fundWithdrawal(HttpServletRequest request,
                                       @RequestParam("type") Integer type,
                                       @RequestParam("money") Integer money) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        if (type != 1 && type != 2)
            return ResponseInfo.fail("类型错误");

        UserInfoEntity userInfoEntity = userInfoService.getUserWithdrawalBalance(loginusr.getId());

        double withdrawalbalance = userInfoEntity.getWithdrawalBalance().doubleValue();
        double fundbalance = userInfoEntity.getFundBalance().doubleValue();

        if (type == 1) {

            if (fundbalance < money)
                return ResponseInfo.fail("基金收益余额不足");
            //转账记录也包含在内
            userInfoService.updateUserIncome(FUND_TO_WITHDRAWAL, loginusr.getId(), money);

        } else if (type == 2) {

            if (withdrawalbalance < money)
                return ResponseInfo.fail("现金收益余额不足");
            //转账记录也包含在内
            userInfoService.updateUserIncome(WITHDRAWAL_TO_FUND, loginusr.getId(), money);
        }
        return ResponseInfo.success();
    }


    @GetMapping("/purchaseFudai")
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

//
//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.eq("user_id", loginusr.getId());
//        queryWrapper.eq("transaction_name", fudaiEntity.getName());
//        queryWrapper.eq("transaction_status", 1);
//        TransactionRecordsEntity tr = transactionRecordsService.getOne(queryWrapper);
//
//        if (tr != null)
//            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");
//
//        QueryWrapper queryWrapper1 = new QueryWrapper();
//        queryWrapper1.eq("user_id", loginusr.getId());
//        queryWrapper1.eq("transaction_name", fudaiEntity.getName());
//        queryWrapper1.eq("transaction_status", 2);
//        TransactionRecordsEntity tr = transactionRecordsService.getOne(queryWrapper1);
//        if (tr != null)
//            return ResponseInfo.fail("该产品限购一份!");

        TransactionRecordsEntity tr = new TransactionRecordsEntity();
        tr.setUserId(loginusr.getId());
        tr.setUserName(loginusr.getName());
        tr.setTransactionName(fudaiEntity.getName());
        tr.setTransactionMoney(BigDecimal.valueOf(fudaiEntity.getSeedMoney()));
        tr.setProductCount(1);
        tr.setProductUnitPrice(fudaiEntity.getSeedMoney());

        return qieziPay.pay(tr, wayCode);
    }


    @GetMapping("/purchaseLicai")
    @ApiOperation("购买理财,前端控制访问速度")
    @AccessLimit(apiTokenCycle = 5)
    @ApiImplicitParams({
            @ApiImplicitParam(value = "数量", name = "count", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(value = "支付方式", name = "wayCode", dataType = "String", paramType = "query", required = true)
    })
    public ResponseInfo purchaseLicai(HttpServletRequest request,
                                      @RequestParam("count") Integer count,
                                      @RequestParam("wayCode") @NotNull(message = "支付方式不能为空") String wayCode) {

        String token = request.getHeader("token");

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);

        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        LicaiEntity licaiEntity = licaiService.getById(1);

//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.eq("user_id", loginusr.getId());
//        queryWrapper.eq("transaction_name", licaiEntity.getName());
//        queryWrapper.eq("transaction_status", 1);
//        TransactionRecordsEntity tr = transactionRecordsService.getOne(queryWrapper);
//
//        if (tr != null)
//            return ResponseInfo.fail("为保证资金安全,请完成上一笔支付!");

        int paymoney = licaiEntity.getSeedMoney() * count;
        TransactionRecordsEntity tr = new TransactionRecordsEntity();
        tr.setUserId(loginusr.getId());
        tr.setUserName(loginusr.getName());
        tr.setTransactionName(licaiEntity.getName());
        tr.setTransactionMoney(BigDecimal.valueOf(paymoney));
        tr.setProductCount(count);
        tr.setProductUnitPrice(licaiEntity.getSeedMoney());

        return qieziPay.pay(tr, wayCode);

    }


    @PostMapping("/withdrawal")
    @ApiOperation("提现")
    @AccessLimit(apiTokenCycle = 5)
    public ResponseInfo withdrawal(HttpServletRequest request,
                                   @RequestBody @Validated(ValidtorGroup.insert.class) UserWithdrawalEntity userWithdrawalEntity) {

        //http://timor.tech/api/holiday/year

        //DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");


        Boolean isholiday = DateTimeUtil.isHoliday();
        boolean isweekend = DateTimeUtil.isWeekend();
        if (isholiday == null) {

            if (isweekend)
                return ResponseInfo.fail("周末禁止提现!");

        } else if (isholiday.booleanValue()) {

            return ResponseInfo.fail("节假日禁止提现!");
        }

        if (!DateTimeUtil.isWithinRange(LocalTime.of(9, 0), LocalTime.of(17, 0))) {
            return ResponseInfo.fail("非工作时间禁止提现!");
        }


        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");

        int prewidrawalcount = redisUserinfo.getPreWithdrawalCount(String.valueOf(loginusr.getId()));

        if (prewidrawalcount >= 2) {
            return ResponseInfo.fail("24小时内只能提现二次!");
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
//        double total = CalculationUtils.mul(String.valueOf(withdrawal), String.valueOf(1.06)) + 2;
//        double total = withdrawal;
        if (withdrawal > balance.doubleValue()) {
            return ResponseInfo.fail("余额不足,请查看所剩余额是否足够抵扣税费");
        }
        boolean issucc = qieziPay.replacePay(String.valueOf(loginusr.getId()), loginusr.getName(),
                userInfoEntity.getBankCardNumber(),
                userInfoEntity.getBankAddr(),
                userInfoEntity.getBankName(),
                loginusr.getPhone(),
                withdrawal);

        if (issucc) {
            userInfoService.updateUserIncome(IncomeConstant.WITHDRAWAL, loginusr.getId(), withdrawal);
            return ResponseInfo.success("发起提现成功!");
        } else {
            return ResponseInfo.success("发起提现失败!");
        }
    }

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/details")
    @ApiOperation("资金明细")
    public ResponseInfo<List<FinancialDetails>> detail(HttpServletRequest request) {

        String token = request.getHeader("token");
        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if (loginusr == null)
            return ResponseInfo.fail("用户不存在");


        List<FinancialDetails> financialDetails = new ArrayList<>();

        FudaiEntity fudaiEntity = fudaiService.getById(1);
        ShareholdingEntity shareholdingEntity = shareholdingService.getById(1);
        LicaiEntity licaiEntity = licaiService.getById(1);
        FundEntity fundEntity = fundService.getById(1);
        //签到明细
        updateSignInDetails(loginusr.getId(), financialDetails);
        //福袋
        updateLudaiIncomeDetails(loginusr.getId(), financialDetails, fudaiEntity);
        //理财
        updateLicaiIncomeDetails(loginusr.getId(), financialDetails, licaiEntity);
        //原始股
        updateShareIncomeDetails(loginusr.getId(), financialDetails, shareholdingEntity);

        //基金
        updateFundIncomeDetails(loginusr.getId(), financialDetails, fundEntity);
        //交易明细（购买和提现）
        updateTrasactionDetails(loginusr.getId(), financialDetails, fudaiEntity, licaiEntity, shareholdingEntity, fundEntity);


        //时间排序
        List<FinancialDetails> res = financialDetails.stream()
                .sorted(Comparator.comparing(FinancialDetails::getTime).reversed())
                .collect(Collectors.toList());

        return ResponseInfo.success(res);

    }

    void updateSignInDetails(int userid, List<FinancialDetails> financialDetails) {


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", userid);
        List<SignInEntity> signInEntities = signInService.list(queryWrapper);
        if (signInEntities != null && signInEntities.size() > 0) {
            signInEntities.stream().forEach(item -> {
                FinancialDetails t = new FinancialDetails();
                t.setLeftTop("签到");
                t.setRightTop(item.getReward().intValue() + "元");
                t.setTime(item.getCreateTime());
                t.setRightBottom(item.getCreateTime().format(formatter));
                financialDetails.add(t);
            });
        }
    }

    void updateTrasactionDetails(int userid, List<FinancialDetails> financialDetails,
                                 FudaiEntity fudaiEntity, LicaiEntity licaiEntity, ShareholdingEntity shareholdingEntity, FundEntity fundEntity) {

        QueryWrapper queryWrapper1 = new QueryWrapper();
//        queryWrapper1.eq("transaction_status", 2);
        queryWrapper1.eq("user_id", userid);
        List<TransactionRecordsEntity> trList = transactionRecordsService.list(queryWrapper1);

        if (trList != null && trList.size() > 0) {
            trList.stream().forEach(item -> {
                FinancialDetails t = new FinancialDetails();
                t.setTime(item.getCreateTime());
                if (item.getTransactionName().compareTo("提现") == 0) {
                    t.setLeftTop("提现金额");
                    t.setLeftBottom(String.valueOf(item.getTransactionMoney().intValue()));
                    t.setMidTop("提现时间");
                    t.setMidBottom(item.getCreateTime().format(formatter));
                    t.setRightTop("提现状态");
                    int sta = item.getTransactionStatus();
                    if (sta == 1)
                        t.setRightBottom("提现中");
                    else if (sta == 2)
                        t.setRightBottom("成功");
                    else
                        t.setRightBottom("失败");

                }
                /*福袋成功收益单独放到福袋收益去统计*/
                else if (item.getTransactionName().compareTo(fudaiEntity.getName()) == 0) {
                    t.setLeftTop("产品购买：" + item.getTransactionName());
                    t.setLeftBottom("数量：" + item.getProductCount() + "份");
                    t.setMidTop("获得额度：" + fudaiEntity.getStartMoney());
                    t.setRightTop(item.getTransactionMoney().intValue() + "元");
                    t.setRightBottom(item.getCreateTime().format(formatter));
                    int sta = item.getTransactionStatus();
                    if (sta != 2)
                        t.setMidBottom("失败");
                    else return;
                } else if (item.getTransactionName().compareTo(shareholdingEntity.getName()) == 0) {

                    t.setLeftTop("产品购买：" + item.getTransactionName());
                    t.setLeftBottom((item.getProductCount() * shareholdingEntity.getShare()) + "原始股");
                    t.setMidTop("每周五分红：" + (item.getProductCount() * shareholdingEntity.getWeeklyIncome()) + "元");
                    t.setRightTop(item.getTransactionMoney().intValue() + "元");
                    t.setRightBottom(item.getCreateTime().format(formatter));
                    int sta = item.getTransactionStatus();
                    if (sta == 1)
                        t.setMidBottom("购买中");
                    else if (sta == 2)
                        t.setMidBottom("成功");
                    else
                        t.setMidBottom("失败");
                } else if (item.getTransactionName().compareTo(licaiEntity.getName()) == 0) {
                    t.setLeftTop("产品购买：" + item.getTransactionName());
                    t.setLeftBottom("数量：" + item.getProductCount() + "份");
                    t.setMidTop("每日：" + (item.getProductCount() * licaiEntity.getDailyIncome()) + "元");
                    t.setRightTop(item.getTransactionMoney().intValue() + "元");
                    t.setRightBottom(item.getCreateTime().format(formatter));

                    int sta = item.getTransactionStatus();
                    if (sta == 1)
                        t.setMidBottom("购买中");
                    else if (sta == 2)
                        t.setMidBottom("成功");
                    else
                        t.setMidBottom("失败");

                } else if (item.getTransactionName().compareTo(fundEntity.getInvestmentName()) == 0) {

                    int price = fundEntity.getInvestmentPrice();
                    int dailyincome = (int) (item.getProductCount() * price * fundEntity.getInvestmentDailyrate().doubleValue());
                    t.setLeftTop("基金购买：" + item.getTransactionName());
                    t.setLeftBottom("数量：" + item.getProductCount() + "份");
                    t.setMidTop("每日：" + dailyincome + "元");
                    t.setRightTop(item.getTransactionMoney().intValue() + "元");
                    t.setRightBottom(item.getCreateTime().format(formatter));

                    int sta = item.getTransactionStatus();
                    if (sta == 1)
                        t.setMidBottom("购买中");
                    else if (sta == 2)
                        t.setMidBottom("成功");
                    else
                        t.setMidBottom("失败");

                } else if (item.getTransactionName().compareTo(fundEntity.getReinvestmentName()) == 0) {


                    int price = fundEntity.getInvestmentPrice();
                    int dailyincome = (int) (item.getProductCount() * price * fundEntity.getReinvestmentDailyrate().doubleValue());

                    t.setLeftTop("基金购买：" + item.getTransactionName());
                    t.setLeftBottom("数量：" + item.getProductCount() + "份");
                    t.setMidTop("每日：" + dailyincome + "元");
                    t.setRightTop(item.getTransactionMoney().intValue() + "元");
                    t.setRightBottom(item.getCreateTime().format(formatter));

                    int sta = item.getTransactionStatus();
                    if (sta == 1)
                        t.setMidBottom("购买中");
                    else if (sta == 2)
                        t.setMidBottom("成功");
                    else
                        t.setMidBottom("失败");

                } else
                    t.setLeftTop(item.getTransactionName());
                if (item.getTransactionStatus() != 1)
                    financialDetails.add(t);
            });
        }
    }

    void updateFundIncomeDetails(int userid, List<FinancialDetails> financialDetails, FundEntity fundEntity) {

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", userid);
        List<FundIncomeEntity> fundIncomeEntities = fundIncomeService.list(queryWrapper);

        if (fundIncomeEntities != null && fundIncomeEntities.size() > 0) {

            fundIncomeEntities.stream().forEach(item -> {
                FinancialDetails t = new FinancialDetails();
                t.setLeftTop("定投基金收益");
                t.setLeftBottom("" + item.getInvestmentDailyincome());
                t.setMidTop("复投基金收益");
                t.setMidBottom("" + item.getReinvestmentDailyincome());
                t.setRightTop(item.getCreateTime().format(formatter));
                t.setRightBottom(item.getStatusTxt());
                t.setTime(item.getCreateTime());

                financialDetails.add(t);
            });
        }
    }

    void updateLudaiIncomeDetails(int userid, List<FinancialDetails> financialDetails, FudaiEntity fudaiEntity) {

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", userid);
        List<FudaiIncomeEntity> fudaiIncomeEntities = fudaiIncomeService.list(queryWrapper);

        if (fudaiIncomeEntities != null && fudaiIncomeEntities.size() > 0) {

            fudaiIncomeEntities.stream().forEach(item -> {
                FinancialDetails t = new FinancialDetails();
                t.setLeftTop("产品购买：" + fudaiEntity.getName());
                t.setLeftBottom("数量：1份");
                t.setMidTop("获得额度：" + item.getIncome());
                t.setRightTop(fudaiEntity.getSeedMoney().intValue() + "元");
                t.setRightBottom(item.getCreateTime().format(formatter));
                t.setTime(item.getCreateTime());

                financialDetails.add(t);
            });
        }
    }

    void updateLicaiIncomeDetails(int userid, List<FinancialDetails> financialDetails, LicaiEntity licaiEntity) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", userid);
        List<LicaiIncomeEntity> licaiIncomeEntities = licaiIncomeService.list(queryWrapper);

        if (licaiIncomeEntities != null && licaiIncomeEntities.size() > 0) {
            licaiIncomeEntities.stream().forEach(item -> {

                FinancialDetails t = new FinancialDetails();
                t.setLeftTop("产品类型：" + licaiEntity.getName());
                t.setLeftBottom("数量：" + item.getProdcutCount() + "份");
                t.setMidTop("每日收益：" + item.getDayilyIncome() + "元");
                t.setRightTop((item.getSeekMoney() == null ? 0 : item.getSeekMoney().intValue()) + "元");
                t.setRightBottom(item.getCreateTime().format(formatter));
                t.setTime(item.getCreateTime());
                financialDetails.add(t);

            });
        }
    }

    void updateShareIncomeDetails(int userid, List<FinancialDetails> financialDetails, ShareholdingEntity shareholdingEntity) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", userid);
        List<ShareIncomeEntity> shareIncomeEntities = shareIncomeService.list(queryWrapper);
        if (shareIncomeEntities != null && shareIncomeEntities.size() > 0) {

            shareIncomeEntities.stream().forEach(item -> {
                FinancialDetails t = new FinancialDetails();
                t.setLeftTop("产品类型：" + shareholdingEntity.getName());
                t.setLeftBottom(item.getShareCount() + "原始股");
                t.setMidTop("每周五分红：" + item.getWeeklyIncome() + "元");
                t.setRightTop(item.getSeekMoney().intValue() + "元");
                t.setRightBottom(item.getCreateTime().format(formatter));
                t.setTime(item.getCreateTime());
                financialDetails.add(t);
            });
        }
    }
}
